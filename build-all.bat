@echo off
echo =========================================
echo Building all microservices...
echo =========================================

cd config-server
call mvn clean package -DskipTests
cd ..

cd eureka-server
call mvn clean package -DskipTests
cd ..

cd api-gateway
call mvn clean package -DskipTests
cd ..

cd user-service
call mvn clean package -DskipTests
cd ..

cd notification-service
call mvn clean package -DskipTests
cd ..

echo =========================================
echo Starting Docker containers...
echo =========================================

docker-compose up -d --build

echo =========================================
echo Waiting for services to start...
echo =========================================

timeout /t 30

echo =========================================
echo Services started successfully!
echo =========================================
echo Eureka Dashboard: http://localhost:8761
echo API Gateway: http://localhost:8080
echo Swagger UI: http://localhost:8080/swagger-ui.html
echo User Service: http://localhost:8082
echo Notification Service: http://localhost:8083
echo Config Server: http://localhost:8888
echo =========================================
pause