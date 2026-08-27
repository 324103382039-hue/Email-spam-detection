# -----------------------------------------------------------------------------
# Multi-stage Dockerfile for Email Spam Detection System (Java Spring Boot)
# Deployable to Render, Railway, Fly.io, Koyeb, AWS, or any Docker platform
# -----------------------------------------------------------------------------

# Stage 1: Build the application
FROM maven:3.9.6-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY dataset ./dataset
COPY src ./src

# Build JAR with in-memory fallback enabled for cloud deployment
RUN mvn clean package -DskipTests=true

# Stage 2: Runtime image
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app

# Copy dataset and packaged jar
COPY --from=builder /app/dataset ./dataset
COPY --from=builder /app/target/email-spam-detection-1.0.0.jar app.jar

# Set port environment variable
ENV PORT=8080
ENV SPRING_PROFILES_ACTIVE=dev

EXPOSE 8080

# Run Spring Boot application
ENTRYPOINT ["sh", "-c", "java -Dserver.port=${PORT:-8080} -jar app.jar"]
