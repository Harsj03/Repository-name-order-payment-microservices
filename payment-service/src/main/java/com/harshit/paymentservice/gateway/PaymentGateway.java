package com.harshit.paymentservice.gateway;

import java.math.BigDecimal;

public interface PaymentGateway {

    String processPayment(BigDecimal amount);
}