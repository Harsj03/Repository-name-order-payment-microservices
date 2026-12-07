package com.harshit.paymentservice.event;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class PaymentResultProducer {

    private static final String TOPIC = "payment-result";

    private final KafkaTemplate<String, PaymentResultEvent> kafkaTemplate;

    public PaymentResultProducer(
            KafkaTemplate<String, PaymentResultEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishPaymentResultEvent(PaymentResultEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.getOrderId().toString(),
                event
        );
    }
}