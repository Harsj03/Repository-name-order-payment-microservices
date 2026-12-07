package com.harshit.orderservice.service;

import java.util.List;
import java.util.Optional;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.harshit.orderservice.client.PaymentClient;
import com.harshit.orderservice.event.OrderCreatedEvent;
import com.harshit.orderservice.event.OrderEventProducer;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;


import com.harshit.orderservice.dto.OrderRequestDTO;
import com.harshit.orderservice.dto.OrderResponseDTO;
import com.harshit.orderservice.dto.PaymentRequestDTO;
import com.harshit.orderservice.dto.PaymentResponseDTO;
import com.harshit.orderservice.entity.Order;
import com.harshit.orderservice.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

/**
 * Contains business logic for order-related operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final PaymentClient paymentClient;
    private final OrderEventProducer orderEventProducer;

    // Retrieves all orders from the database.
    public List<OrderResponseDTO> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // Retrieves an order by its ID.
    public Optional<OrderResponseDTO> getOrderById(Long orderId) {

        return orderRepository.findById(orderId)
                .map(this::mapToResponseDTO);
    }

    // Creates and saves a new order.
    public OrderResponseDTO createOrder(OrderRequestDTO request) {

        Order order = new Order();

        order.setProductName(request.getProductName());
        order.setQuantity(request.getQuantity());
        order.setAmount(request.getAmount());
        order.setStatus("CREATED");
        order.setPaymentMethod(request.getPaymentMethod());

        Order savedOrder = orderRepository.save(order);

        // Feign-based synchronous payment call (temporarily disabled)
/*
PaymentRequestDTO paymentRequest = new PaymentRequestDTO();
paymentRequest.setOrderId(savedOrder.getOrderId());
paymentRequest.setAmount(savedOrder.getAmount());
paymentRequest.setPaymentMethod(request.getPaymentMethod());

PaymentResponseDTO paymentResponse =
        paymentClient.createPayment(paymentRequest);
*/

// Kafka-based asynchronous payment flow
        OrderCreatedEvent event = new OrderCreatedEvent(
                savedOrder.getOrderId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity(),
                savedOrder.getAmount(),
                request.getPaymentMethod()
        );

        orderEventProducer.publishOrderCreatedEvent(event);

        return mapToResponseDTO(savedOrder);
    }

    // Updates an existing order using its ID.
    public Optional<OrderResponseDTO> updateOrder(
            Long orderId, OrderRequestDTO request) {

        Optional<Order> existingOrder = orderRepository.findById(orderId);

        if (existingOrder.isPresent()) {

            Order order = existingOrder.get();

            order.setProductName(request.getProductName());
            order.setQuantity(request.getQuantity());
            order.setAmount(request.getAmount());
            order.setStatus("UPDATED");

            Order updatedOrder = orderRepository.save(order);

            return Optional.of(mapToResponseDTO(updatedOrder));
        }

        return Optional.empty();
    }

    // Deletes an existing order using its ID.
    public boolean deleteOrder(Long orderId) {

        if (!orderRepository.existsById(orderId)) {
            return false;
        }

        orderRepository.deleteById(orderId);

        return true;
    }

    // Converts Order entity into OrderResponseDTO.
    private OrderResponseDTO mapToResponseDTO(Order order) {

        OrderResponseDTO response = new OrderResponseDTO();

        response.setOrderId(order.getOrderId());
        response.setProductName(order.getProductName());
        response.setQuantity(order.getQuantity());
        response.setAmount(order.getAmount());
        response.setStatus(order.getStatus());

        return response;
    }
    @CircuitBreaker(
            name = "paymentService",
            fallbackMethod = "paymentFallback"
    )
    @Retry(
            name = "paymentRetry",
            fallbackMethod = "paymentRetryFallback"
    )
    @RateLimiter(
            name = "paymentRateLimiter",
            fallbackMethod = "paymentRateLimitFallback"
    )
    @Bulkhead(
            name = "paymentBulkhead",
            type = Bulkhead.Type.SEMAPHORE,
            fallbackMethod = "paymentBulkheadFallback"
    )
    public PaymentResponseDTO createPayment(PaymentRequestDTO request) {
        return paymentClient.createPayment(request);
    }
    public PaymentResponseDTO paymentFallback(
            PaymentRequestDTO request,
            Throwable throwable) {

        log.error("Payment Service unavailable: {}", throwable.getMessage());

        throw new RuntimeException("Payment Service is currently unavailable");
    }

    public PaymentResponseDTO paymentRetryFallback(
            PaymentRequestDTO request,
            Throwable throwable) {

        log.error("Payment Service failed after all retry attempts: {}",
                throwable.getMessage());

        throw new RuntimeException(
                "Payment Service unavailable after retry attempts");
    }
    public PaymentResponseDTO paymentRateLimitFallback(
            PaymentRequestDTO request,
            Throwable throwable) {

        log.error("Payment Rate Limit exceeded: {}",
                throwable.getMessage());

        throw new RuntimeException(
                "Too many payment requests. Please try again later.");
    }

    public PaymentResponseDTO paymentBulkheadFallback(
            PaymentRequestDTO request,
            Throwable throwable) {

        log.error("Payment Bulkhead limit exceeded: {}", throwable.getMessage());

        throw new RuntimeException(
                "Payment Service is busy. Please try again later.");
    }

    // Updates order status based on payment result received from Kafka.
    public void updateOrderStatus(Long orderId, String paymentStatus) {

        Optional<Order> existingOrder = orderRepository.findById(orderId);

        if (existingOrder.isEmpty()) {
            log.warn("Order not found for ID: {}", orderId);
            return;
        }

        Order order = existingOrder.get();

        if ("SUCCESS".equalsIgnoreCase(paymentStatus)) {

            order.setStatus("CONFIRMED");

        } else if ("FAILED".equalsIgnoreCase(paymentStatus)) {

            order.setStatus("CANCELLED");

        }else if ("PENDING".equalsIgnoreCase(paymentStatus)) {

            log.info("Payment is pending for Order ID: {}. Keeping order status unchanged.", orderId);
            return;

        } else {

            log.error("Unknown payment status: {}", paymentStatus);
            return;
        }

        orderRepository.save(order);

        log.info("Order ID: {} updated to status: {}",
                orderId, order.getStatus());
    }


}