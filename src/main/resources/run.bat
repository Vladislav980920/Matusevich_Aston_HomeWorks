@echo off
echo =========================================
echo User Service Application (Hibernate)
echo =========================================

REM Проверка наличия Maven
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo Maven not found. Please install Maven first.
    exit /b 1
)

REM Проверка наличия Java
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo Java not found. Please install Java 11+.
    exit /b 1
)

REM Очистка и сборка проекта
echo Building project...
call mvn clean compile

REM Запуск приложения
echo Starting application...
call mvn exec:java -Dexec.mainClass="com.userservice.Application"

pause