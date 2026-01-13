# Multi-stage build for Spring Boot Product Service
FROM eclipse-temurin:21-jdk-alpine AS builder

# Install curl for health checks in build stage
RUN apk --no-cache add curl

# Set working directory
WORKDIR /app

# First, build the common-security dependency
WORKDIR /app/common-security
COPY securehub-common-security/pom.xml .
COPY securehub-common-security/src ./src

# Install common-security to local maven repo
RUN apk add --no-cache maven && \
    mvn clean install -DskipTests

# Now build the product service
WORKDIR /app/product-service
COPY securehub-product-service/pom.xml .

# Download dependencies
RUN mvn dependency:go-offline -B

# Copy source code and build
COPY securehub-product-service/src ./src
RUN mvn clean package -DskipTests

# Production stage
FROM eclipse-temurin:21-jre-alpine

# Install curl for health checks
RUN apk --no-cache add curl

# Create non-root user
RUN addgroup -g 1001 -S appgroup && \
    adduser -u 1001 -S appuser -G appgroup

# Set working directory
WORKDIR /app

# Copy JAR from builder stage
COPY --from=builder /app/product-service/target/*.jar app.jar

# Change ownership
RUN chown -R appuser:appgroup /app

# Switch to non-root user
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:5055/actuator/health || exit 1

# Expose port
EXPOSE 5055

# Run application with JVM optimizations
ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-Xmx512m", "-Xms256m", "-jar", "app.jar"]
