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

## API Endpoints

### Order Service

| Method | Endpoint        | Description              | HTTP Status    |
| ------ | --------------- | ------------------------ | -------------- |
| GET    | `/orders`       | Retrieve all orders      | 200 OK         |
| GET    | `/orders/{id}`  | Retrieve order by ID     | 200 OK         |
| POST   | `/orders`       | Create a new order       | 201 Created    |
| PUT    | `/orders/{id}`  | Update an existing order | 200 OK         |
| DELETE | `/orders/{id}`  | Delete an order          | 204 No Content |
| POST   | `/test-payment` | Test payment integration | 200 OK         |

### Payment Service

| Method | Endpoint             | Description            | HTTP Status                    |
| ------ | -------------------- | ---------------------- | ------------------------------ |
| GET    | `/api/payments`      | Retrieve all payments  | 200 OK                         |
| GET    | `/api/payments/{id}` | Retrieve payment by ID | 200 OK / 404 Not Found         |
| POST   | `/api/payments`      | Create a payment       | 201 Created                    |
| PUT    | `/api/payments/{id}` | Update a payment       | 200 OK / 404 Not Found         |
| DELETE | `/api/payments/{id}` | Delete a payment       | 204 No Content / 404 Not Found |


## Author
Harshit Jain
