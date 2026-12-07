package com.harshit.orderservice.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import com.harshit.orderservice.dto.PaymentRequestDTO;
import com.harshit.orderservice.dto.PaymentResponseDTO;

import com.harshit.orderservice.dto.ApiResponseDTO;
import com.harshit.orderservice.dto.OrderRequestDTO;
import com.harshit.orderservice.dto.OrderResponseDTO;
import com.harshit.orderservice.exception.OrderNotFoundException;
import com.harshit.orderservice.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Handles incoming HTTP requests related to orders.
 */
@RestController
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // Retrieves all orders and returns HTTP 200 OK.
    @GetMapping("/orders")
    public ResponseEntity<ApiResponseDTO<List<OrderResponseDTO>>> getAllOrders() {

        List<OrderResponseDTO> orders = orderService.getAllOrders();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(buildResponse(orders, "Orders retrieved successfully"));
    }

    // Retrieves a specific order using its ID.
    //@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/orders/{id}")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> getOrderById(
            @PathVariable("id") Long orderId) {

        OrderResponseDTO order = orderService.getOrderById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with ID: " + orderId));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(buildResponse(order, "Order details retrieved successfully"));
    }

    // Creates a new order and returns HTTP 201 Created.
    //@PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/orders")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> createOrder(
            @Valid @RequestBody OrderRequestDTO request) {

        OrderResponseDTO order = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(buildResponse(order, "Order created successfully"));
    }

    // Updates an existing order and returns HTTP 200 OK.
    @PutMapping("/orders/{id}")
    public ResponseEntity<ApiResponseDTO<OrderResponseDTO>> updateOrder(
            @PathVariable("id") Long orderId,
            @Valid @RequestBody OrderRequestDTO request) {

        OrderResponseDTO order = orderService.updateOrder(orderId, request)
                .orElseThrow(() -> new OrderNotFoundException(
                        "Order not found with ID: " + orderId));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(buildResponse(order, "Order updated successfully"));
    }

    // Deletes an existing order and returns HTTP 204 No Content.
    @DeleteMapping("/orders/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable("id") Long orderId) {

        boolean deleted = orderService.deleteOrder(orderId);

        if (!deleted) {
            throw new OrderNotFoundException(
                    "Order not found with ID: " + orderId);
        }

        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    // Builds a common response structure for successful API operations.
    private <T> ApiResponseDTO<T> buildResponse(T data, String message) {

        ApiResponseDTO<T> response = new ApiResponseDTO<>();

        response.setSuccess(true);
        response.setMessage(message);
        response.setData(data);
        response.setTimestamp(LocalDateTime.now());

        return response;
    }
    @PostMapping("/test-payment")
    public ResponseEntity<PaymentResponseDTO> testPayment(
            @RequestBody PaymentRequestDTO request) {

        PaymentResponseDTO response = orderService.createPayment(request);

        return ResponseEntity.ok(response);
    }


}