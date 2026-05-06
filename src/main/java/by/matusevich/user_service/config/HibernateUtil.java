package by.matusevich.user_service.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final Logger logger = LogManager.getLogger(HibernateUtil.class);
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            logger.info("Initializing Hibernate SessionFactory...");
            SessionFactory factory = new Configuration().configure().buildSessionFactory();
            logger.info("Hibernate SessionFactory created successfully");
            return factory;
        } catch (Throwable ex) {
            logger.error("Initial SessionFactory creation failed: " + ex.getMessage(), ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        logger.info("Closing Hibernate SessionFactory...");
        getSessionFactory().close();
        logger.info("Hibernate SessionFactory closed");
    }
}
