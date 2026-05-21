#!/bin/bash

echo "========================================="
echo "Diagnostics"
echo "========================================="

echo "1. Docker version:"
docker --version

echo "2. Docker Compose version:"
docker-compose --version

echo "3. Running containers:"
docker ps -a

echo "4. Container logs (last 10 lines):"
for container in config-server eureka-server api-gateway user-service notification-service postgres-user zookeeper kafka; do
    echo "--- $container ---"
    docker logs --tail 10 $container 2>&1
done

echo "5. Network connectivity:"
docker run --rm --network homeworks-aston_microservices-network alpine ping -c 2 user-service
docker run --rm --network homeworks-aston_microservices-network alpine ping -c 2 kafka

echo "========================================="