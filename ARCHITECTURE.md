\# System Architecture



```mermaid

flowchart TD

&#x20;   A\[Client] --> B\[API Gateway :8080]

&#x20;   B --> C\[Eureka Server :8761]

&#x20;   B --> D\[Order Service :8082]

&#x20;   B --> E\[Payment Service :8083]



&#x20;   D --> F\[(Order PostgreSQL DB)]

&#x20;   E --> G\[(Payment PostgreSQL DB)]



&#x20;   D -->|Order Created Event| H\[Apache Kafka]

&#x20;   H --> E

&#x20;   E -->|Payment Result Event| H

&#x20;   H --> D



&#x20;   D --> I\[JWT Authentication]

&#x20;   E --> J\[JWT Validation]

&#x20;   D --> K\[Resilience4j]

&#x20;   E --> K

```

