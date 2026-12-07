# Order Payment Microservices

Java 17 | Spring Boot 3 | Microservices | Kafka | PostgreSQL | JWT | Docker

## Services
- API Gateway – 8080
- Eureka Server – 8761
- Order Service – 8082
- Payment Service – 8083

## Features
- REST APIs and CRUD operations
- JWT Authentication
- Eureka Service Discovery
- API Gateway and OpenFeign
- Kafka Event-Driven Communication
- Saga Pattern
- Duplicate Payment Handling
- Resilience4j: Circuit Breaker, Retry, Rate Limiter
- PostgreSQL and Spring Data JPA
- Docker Compose

## Databases
- Order Service: order_payment_db
- Payment Service: payment_db

## Environment Variables
DB_PASSWORD, PAYMENT_DB_PASSWORD, JWT_SECRET, JWT_EXPIRATION_MS

## Build
mvn clean package

## Run
docker compose up -d --build

## Author
Harshit Jain
