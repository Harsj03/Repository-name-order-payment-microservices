
FROM maven:3.9.9-eclipse-temurin-17 AS builder

WORKDIR /app

COPY . .

ARG MODULE

RUN mvn -pl ${MODULE} -am clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

ARG MODULE

COPY --from=builder /app/${MODULE}/target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
