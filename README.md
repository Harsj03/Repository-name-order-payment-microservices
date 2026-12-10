# Order Payment Microservices

A Spring Boot-based microservices application demonstrating order management and asynchronous payment processing using Apache Kafka.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Data JPA / Hibernate
- PostgreSQL
- Apache Kafka
- Spring Security / JWT
- OpenFeign
- Resilience4j
- Maven
- Docker

## Microservices Architecture

| Service | Port | Responsibility |
|---|---:|---|
| Eureka Server | 8761 | Service discovery and registration |
| API Gateway | 8080 | Centralized API routing |
| Order Service | 8082 | Order management |
| Payment Service | 8083 | Payment processing |

## Key Features

- Order CRUD operations
- Payment CRUD operations
- Asynchronous communication using Apache Kafka
- Event-driven order and payment processing
- JWT-based authentication
- Service discovery using Eureka
- API Gateway for request routing
- Circuit Breaker, Retry and Rate Limiter configurations using Resilience4j
- Duplicate payment prevention using order ID
- PostgreSQL database integration
- Docker-based infrastructure
- Kafka retry and Dead Letter Topic (DLT) handling using @RetryableTopic

## Architecture

```mermaid
flowchart TD
    A[Client] --> B[API Gateway :8080]
    B --> D[Order Service :8082]
    B --> E[Payment Service :8083]

    C[Eureka Server :8761] -. Service Discovery .-> B
    C -. Service Discovery .-> D
    C -. Service Discovery .-> E

    D --> F[(Order PostgreSQL DB)]
    E --> G[(Payment PostgreSQL DB)]

    D -->|Order Created Event| H[Apache Kafka]
    H --> E

    E -->|Payment Result Event| H
    H --> D
```

For more details, see [ARCHITECTURE.md](ARCHITECTURE.md).

## Order Processing Workflow

1. Client sends an order creation request.
2. Order Service validates and saves the order.
3. Order Service publishes an `order-created` event to Kafka.
4. Payment Service consumes the event and processes payment.
5. Payment Service publishes the payment result event.
6. Order Service consumes the result and updates the order status
7. This workflow follows a choreography-based Saga: if payment fails, the Order Service cancels the order (compensating action).

**Order Status:**
- `CREATED`
- `CONFIRMED`
- `CANCELLED`

## API Endpoints

### Order Service

Base URL: `http://localhost:8082`

| Method | Endpoint |      Description  | HTTP Status |
|-----|-----------|---------------------|------------|
| GET | `/orders` | Retrieve all orders | 200 OK |
| GET | `/orders/{id}` | Retrieve order by ID | 200 OK |
| POST | `/orders` | Create a new order | 201 Created |
| PUT | `/orders/{id}` | Update an existing order | 200 OK |
| DELETE | `/orders/{id}` | Delete an order | 204 No Content |
| POST | `/test-payment` | Test payment integration | 200 OK |

### Payment Service

Base URL: `http://localhost:8083`

| Method | Endpoint | Description | HTTP Status |
|---|---|---|---|
| GET | `/api/payments` | Retrieve all payments | 200 OK |
| GET | `/api/payments/{id}` | Retrieve payment by ID | 200 OK / 404 Not Found |
| POST | `/api/payments` | Create a payment | 201 Created |
| PUT | `/api/payments/{id}` | Update a payment | 200 OK / 404 Not Found |
| DELETE | `/api/payments/{id}` | Delete a payment | 204 No Content / 404 Not Found |

**Note:** Order creation and payment processing are integrated asynchronously using Apache Kafka. Payment results are communicated back to the Order Service through Kafka events.

## How to Run

### Prerequisites

- Java 17
- Maven
- Docker Desktop
- PostgreSQL
- IntelliJ IDEA (recommended)

### Start Infrastructure

Start Docker Desktop and ensure PostgreSQL and Kafka are running.

### Start Microservices

Run the Spring Boot applications in the following order:

1. Eureka Server — Port `8761`
2. Order Service — Port `8082`
3. Payment Service — Port `8083`
4. API Gateway — Port `8080`

Eureka Dashboard:

`http://localhost:8761`

## How to Test

Use Postman to test the REST APIs.

### Order Management

- Create an order.
- Retrieve all orders.
- Retrieve an order by ID.
- Update an existing order.
- Delete an order.

### Successful Payment Scenario

1. Configure the mock payment gateway status as `SUCCESS`.
2. Create an order.
3. Verify that Payment Service processes the payment.
4. Verify that the order status changes to `CONFIRMED`.

### Failed Payment Scenario

1. Configure the mock payment gateway status as `FAILED`.
2. Create an order.
3. Verify that the payment fails.
4. Verify that the order status changes to `CANCELLED`.

### Verify Results

- Check API responses in Postman.
- Verify order and payment records in PostgreSQL.
- Monitor Kafka producer and consumer logs.
- Check registered services in Eureka Dashboard.

## Build

Build the complete Maven project from the root directory:

```bash
mvn clean package
```

## Configuration

Application configuration is maintained through service-specific `application.yml` files and environment variables.

Refer to `.env.example` for the required environment variable structure.

**Never commit actual credentials, passwords or JWT secrets to the repository.**
## Author
Harshit Jain
