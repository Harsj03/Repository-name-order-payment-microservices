package com.harshit.paymentservice.gateway;

import java.math.BigDecimal;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class MockPaymentGateway implements PaymentGateway {

    @Value("${payment.gateway.mock.status}")
    private String paymentStatus;

    @Override
    public String processPayment(BigDecimal amount) {
        log.info("Mock payment gateway status: {}", paymentStatus);
        return paymentStatus;
    }
}