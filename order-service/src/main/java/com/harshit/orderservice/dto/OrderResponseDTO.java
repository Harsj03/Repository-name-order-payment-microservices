package com.harshit.orderservice.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class OrderResponseDTO {

    private Long orderId;
    private String productName;
    private Integer quantity;
    private BigDecimal amount;
    private String status;
}