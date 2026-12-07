
package com.harshit.paymentservice.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.harshit.paymentservice.gateway.PaymentGateway;

import com.harshit.paymentservice.dto.PaymentRequestDTO;
import com.harshit.paymentservice.dto.PaymentResponseDTO;
import com.harshit.paymentservice.entity.Payment;
import com.harshit.paymentservice.repository.PaymentRepository;
import com.harshit.paymentservice.event.OrderCreatedEvent;
import com.harshit.paymentservice.event.PaymentResultEvent;
import com.harshit.paymentservice.event.PaymentResultProducer;
import org.springframework.dao.DataIntegrityViolationException;

import lombok.RequiredArgsConstructor;

/**
 * Contains business logic for payment-related operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentResultProducer paymentResultProducer;
    private final PaymentGateway paymentGateway;
    private final PaymentPersistenceService paymentPersistenceService;
    // Retrieves all payments from the database.
    public List<PaymentResponseDTO> getAllPayments() {
        return paymentRepository.findAll()
                .stream()
                .map(this::mapToResponseDTO)
                .toList();
    }

    // Retrieves a payment by its ID.
    public Optional<PaymentResponseDTO> getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .map(this::mapToResponseDTO);
    }

    // Creates and saves a new payment.
    public PaymentResponseDTO createPayment(PaymentRequestDTO request) {

        Payment payment = new Payment();

        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus("PENDING");
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment = paymentRepository.save(payment);
        return mapToResponseDTO(savedPayment);

    }

    // Creates payment using order details received from Kafka.

    public PaymentResponseDTO createPaymentFromOrderEvent(OrderCreatedEvent event) {

        Optional<Payment> existingPayment =
                paymentRepository.findByOrderId(event.getOrderId());

        if (existingPayment.isPresent()) {
            Payment existing = existingPayment.get();

            log.info("Payment already exists for Order ID: {}",
                    event.getOrderId());

            PaymentResultEvent resultEvent = new PaymentResultEvent(
                    event.getOrderId(),
                    existing.getPaymentStatus()
            );

            paymentResultProducer.publishPaymentResultEvent(resultEvent);

            return mapToResponseDTO(existing);
        }

        Payment payment = new Payment();

        payment.setOrderId(event.getOrderId());
        payment.setAmount(event.getAmount());
        payment.setPaymentMethod(event.getPaymentMethod());
        payment.setPaymentStatus(
                paymentGateway.processPayment(event.getAmount())
        );
        payment.setPaymentDate(LocalDateTime.now());

        Payment savedPayment;

        try {
            savedPayment = paymentPersistenceService.savePayment(payment);

        } catch (DataIntegrityViolationException ex) {

            log.info("Concurrent payment creation detected for Order ID: {}",
                    event.getOrderId());

            Payment concurrentPayment = paymentRepository
                    .findByOrderId(event.getOrderId())
                    .orElseThrow(() -> ex);

            PaymentResultEvent duplicateResult = new PaymentResultEvent(
                    event.getOrderId(),
                    concurrentPayment.getPaymentStatus()
            );

            paymentResultProducer.publishPaymentResultEvent(duplicateResult);

            return mapToResponseDTO(concurrentPayment);
        }

        PaymentResultEvent resultEvent = new PaymentResultEvent(
                event.getOrderId(),
                savedPayment.getPaymentStatus()
        );

        paymentResultProducer.publishPaymentResultEvent(resultEvent);

        return mapToResponseDTO(savedPayment);
    }


    // Converts Payment entity into PaymentResponseDTO.
    private PaymentResponseDTO mapToResponseDTO(Payment payment) {
        PaymentResponseDTO response = new PaymentResponseDTO();

        response.setId(payment.getId());
        response.setOrderId(payment.getOrderId());
        response.setAmount(payment.getAmount());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentDate(payment.getPaymentDate());

        return response;
    }

    // Updates an existing payment using its ID.
    public Optional<PaymentResponseDTO> updatePayment(
            Long id, PaymentRequestDTO request) {

        Optional<Payment> existingPayment = paymentRepository.findById(id);

        if (existingPayment.isPresent()) {

            Payment payment = existingPayment.get();

            payment.setOrderId(request.getOrderId());
            payment.setAmount(request.getAmount());
            payment.setPaymentMethod(request.getPaymentMethod());

            Payment updatedPayment = paymentRepository.save(payment);

            return Optional.of(mapToResponseDTO(updatedPayment));
        }

        return Optional.empty();
    }

    // Deletes an existing payment using its ID.
    public boolean deletePayment(Long id) {

        if (!paymentRepository.existsById(id)) {
            return false;
        }

        paymentRepository.deleteById(id);
        return true;
    }
}
