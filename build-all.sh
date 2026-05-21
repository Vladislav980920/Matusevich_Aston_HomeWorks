#!/bin/bash

echo "========================================="
echo "Building all microservices..."
echo "========================================="

# Build all services
services=("config-server" "eureka-server" "api-gateway" "user-service" "notification-service")

for service in "${services[@]}"
do
    echo "Building $service..."
    cd $service
    mvn clean package -DskipTests
    cd ..
done

echo "========================================="
echo "Starting Docker containers..."
echo "========================================="

docker-compose up -d --build

echo "========================================="
echo "Waiting for services to start..."
echo "========================================="

sleep 30

echo "========================================="
echo "Services started successfully!"
echo "========================================="
echo "Eureka Dashboard: http://localhost:8761"
echo "API Gateway: http://localhost:8080"
echo "Swagger UI: http://localhost:8080/swagger-ui.html"
echo "User Service: http://localhost:8082"
echo "Notification Service: http://localhost:8083"
echo "Config Server: http://localhost:8888"
echo "========================================="