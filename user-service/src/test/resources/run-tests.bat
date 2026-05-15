@echo off
echo =========================================
echo Running Unit and Integration Tests
echo =========================================

echo.
echo [1/3] Running Unit Tests...
call mvn test -Dtest=*Test

echo.
echo [2/3] Running Integration Tests...
call mvn test -Dtest=*IntegrationTest

echo.
echo [3/3] Running All Tests...
call mvn clean verify

echo.
echo Tests completed!
pause