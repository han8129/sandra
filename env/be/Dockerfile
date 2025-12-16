# Stage 1: Build the Spring Boot JAR
FROM maven:3.9.8-eclipse-temurin-21 AS builder

WORKDIR /tmp
COPY pom.xml .
COPY src src
RUN mvn clean package -DskipTests

# Stage 2: Create the runtime image
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app
RUN apk add --no-cache curl
COPY --from=builder /tmp/target/sandra-0.0.1-SNAPSHOT.jar app.jar

# Use build argument for port
ARG PORT=8080
EXPOSE ${PORT}

ENTRYPOINT ["java", "-jar", "app.jar"]
