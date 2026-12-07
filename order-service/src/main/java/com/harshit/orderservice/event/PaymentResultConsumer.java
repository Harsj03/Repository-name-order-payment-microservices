package com.harshit.orderservice.event;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.harshit.orderservice.service.OrderService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class PaymentResultConsumer {

    private final OrderService orderService;

    @KafkaListener(
            topics = "payment-result",
            groupId = "order-service-group"
    )
    public void consumePaymentResult(PaymentResultEvent event) {

        log.info("Payment result received from Kafka");
        log.info("Order ID: {}", event.getOrderId());
        log.info("Payment Status: {}", event.getPaymentStatus());

        orderService.updateOrderStatus(
                event.getOrderId(),
                event.getPaymentStatus()
        );
    }
}