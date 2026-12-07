package com.harshit.paymentservice.dto;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PaymentRequestDTO {

    private Long orderId;

    private BigDecimal amount;

    private String paymentMethod;
}