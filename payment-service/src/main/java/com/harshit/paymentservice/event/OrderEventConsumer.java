package com.harshit.paymentservice.event;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.harshit.paymentservice.service.PaymentService;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.retry.annotation.Backoff;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
@RequiredArgsConstructor
public class OrderEventConsumer {
    private final PaymentService paymentService;

    @RetryableTopic(
            attempts = "3",
            backoff = @Backoff(delay = 1000)
    )
    @KafkaListener(
            topics = "order-created",
            groupId = "payment-service-group",
            concurrency = "2"
    )
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        log.info("Order event received from Kafka");
        log.info("Order ID: {}", event.getOrderId());
        log.info("Product: {}", event.getProductName());
        log.info("Amount: {}", event.getAmount());
        log.info("Payment Method: {}", event.getPaymentMethod());

        paymentService.createPaymentFromOrderEvent(event);

        log.info("OrderCreatedEvent processing completed for Order ID: {}",
                event.getOrderId());    }
}