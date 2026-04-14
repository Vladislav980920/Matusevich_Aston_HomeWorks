package by.matusevich.user_service;

import by.matusevich.user_service.UserConsoleApp;
import by.matusevich.user_service.config.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Application {

    private static final Logger logger = LogManager.getLogger(Application.class);

    public static void main(String[] args) {
        logger.info("Starting User Service Application...");

        if (!checkDatabaseConnection()) {
            logger.error("Cannot connect to database. Application will exit.");
            System.err.println("\n✗ Ошибка: Не удалось подключиться к базе данных PostgreSQL");
            System.err.println("Проверьте:");
            System.err.println("  1. Запущен ли PostgreSQL сервер");
            System.err.println("  2. Правильные ли настройки в hibernate.cfg.xml");
            System.err.println("  3. Существует ли база данных 'userdb'");
            System.exit(1);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutting down application...");
            HibernateUtil.shutdown();
        }));

        try {
            UserConsoleApp app = new UserConsoleApp();
            app.start();
        } catch (Exception e) {
            logger.error("Fatal error in application: {}", e.getMessage(), e);
            System.err.println("\n✗ Критическая ошибка: " + e.getMessage());
        } finally {
            HibernateUtil.shutdown();
        }
    }

    private static boolean checkDatabaseConnection() {
        logger.info("Checking database connection...");

        String url = "jdbc:postgresql://localhost:5432/userdb";
        String username = "postgres";
        String password = "password";

        try {
            org.hibernate.cfg.Configuration configuration = new org.hibernate.cfg.Configuration();
            configuration.configure("hibernate.cfg.xml");

            url = configuration.getProperty("hibernate.connection.url");
            username = configuration.getProperty("hibernate.connection.username");
            password = configuration.getProperty("hibernate.connection.password");
        } catch (Exception e) {
            logger.warn("Could not read hibernate config, using default values: {}", e.getMessage());
        }

        try (Connection conn = DriverManager.getConnection(url, username, password)) {
            logger.info("Database connection successful!");
            return true;
        } catch (SQLException e) {
            logger.error("Database connection failed: {}", e.getMessage());
            return false;
        }
    }
}