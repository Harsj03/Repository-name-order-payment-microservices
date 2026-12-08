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


## How to Test

### 1. Start Infrastructure Services

Start Docker Desktop and run the following services:

- PostgreSQL
- Kafka
- Eureka Server

Eureka Dashboard: `http://localhost:8761`

### 2. Start Microservices

Run the following Spring Boot applications:

1. Order Service — Port `8082`
2. Payment Service — Port `8083`
3. API Gateway — Port `8080`

### 3. Test Order APIs

Use Postman to test the Order Service endpoints:

- Create an order.
- Retrieve all orders.
- Retrieve an order by ID.
- Update an order.
- Delete an order.

### 4. Verify Kafka-Based Payment Processing

1. Send a POST request to create an order.
2. Order Service publishes an `order-created` event to Kafka.
3. Payment Service consumes the event and processes the payment.
4. Payment Service publishes the payment result.
5. Order Service consumes the payment result and updates the order status.

### 5. Verify Payment Scenarios

**Successful Payment**
- Configure mock payment gateway status as `SUCCESS`.
- Create an order.
- Verify that the payment is created and the order status becomes `CONFIRMED`.

**Failed Payment**
- Configure mock payment gateway status as `FAILED`.
- Create an order.
- Verify that the order status becomes `CANCELLED`.

### 6. Verify Results

- Check API responses in Postman.
- Verify order and payment records in PostgreSQL.
- Monitor Kafka consumer logs.
- Check registered services in the Eureka Dashboard.


## Author
Harshit Jain
