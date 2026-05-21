#!/bin/bash

echo "========================================="
echo "Health Check"
echo "========================================="

if curl -s -f http://localhost:8761/actuator/health > /dev/null; then
    echo "Eureka Server is healthy"
else
    echo "Eureka Server is not healthy"
fi

if curl -s -f http://localhost:8888/actuator/health > /dev/null; then
    echo "Config Server is healthy"
else
    echo "Config Server is not healthy"
fi

if curl -s -f http://localhost:8080/actuator/health > /dev/null; then
    echo "API Gateway is healthy"
else
    echo "API Gateway is not healthy"
fi

if curl -s -f http://localhost:8082/actuator/health > /dev/null; then
    echo "User Service is healthy"
else
    echo "User Service is not healthy"
fi

if curl -s -f http://localhost:8083/actuator/health > /dev/null; then
    echo "Notification Service is healthy"
else
    echo "Notification Service is not healthy"
fi

if docker exec postgres-user pg_isready -U postgres > /dev/null 2>&1; then
    echo "PostgreSQL is healthy"
else
    echo "PostgreSQL is not healthy"
fi


if docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list > /dev/null 2>&1; then
    echo "Kafka is healthy"
else
    echo "Kafka is not healthy"
fi

echo "========================================="