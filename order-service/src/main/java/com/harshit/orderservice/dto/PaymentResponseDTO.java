package com.harshit.orderservice.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Contains payment details returned to the client.
 */
@Getter
@Setter
@ToString
public class PaymentResponseDTO {

    private Long id;

    private Long orderId;

    private BigDecimal amount;

    private String paymentStatus;

    private String paymentMethod;

    private LocalDateTime paymentDate;
}