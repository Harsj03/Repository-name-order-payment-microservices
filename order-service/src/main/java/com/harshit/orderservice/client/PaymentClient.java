package com.harshit.orderservice.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


import com.harshit.orderservice.dto.PaymentRequestDTO;
import com.harshit.orderservice.dto.PaymentResponseDTO;


@FeignClient(name = "payment-service")
public interface PaymentClient {

    @PostMapping("/api/payments")
    PaymentResponseDTO createPayment(
            @RequestBody PaymentRequestDTO request);


    @GetMapping("/api/payments/{id}")
    PaymentResponseDTO getPaymentById(@PathVariable Long id);

}