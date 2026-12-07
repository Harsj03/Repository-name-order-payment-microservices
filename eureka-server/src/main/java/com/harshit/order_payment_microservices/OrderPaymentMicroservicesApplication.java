package com.harshit.order_payment_microservices;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class OrderPaymentMicroservicesApplication {

	public static void main(String[] args) {
		SpringApplication.run(OrderPaymentMicroservicesApplication.class, args);
	}

}
