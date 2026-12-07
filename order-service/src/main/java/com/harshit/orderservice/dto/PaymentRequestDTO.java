package com.harshit.orderservice.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class PaymentRequestDTO {

    private Long orderId;

    private BigDecimal amount;

    private String paymentMethod;
}