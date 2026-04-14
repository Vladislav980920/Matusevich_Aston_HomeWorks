package by.matusevich.user_service.dao;


import by.matusevich.user_service.config.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.function.Consumer;
import java.util.function.Function;

public abstract class BaseDAO {

    protected static final Logger logger = LogManager.getLogger(BaseDAO.class);

    protected void executeInTransaction(Consumer<Session> operation) {
        Transaction transaction = null;
        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            operation.accept(session);

            transaction.commit();
            logger.debug("Transaction committed successfully");

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
                logger.error("Transaction rolled back due to error: {}", e.getMessage());
            }
            throw new RuntimeException("Database operation failed", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
                logger.debug("Session closed");
            }
        }
    }

    protected <R> R executeInTransactionWithResult(Function<Session, R> operation) {
        Transaction transaction = null;
        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();

            R result = operation.apply(session);

            transaction.commit();
            logger.debug("Transaction committed successfully");

            return result;

        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
                logger.error("Transaction rolled back due to error: {}", e.getMessage());
            }
            throw new RuntimeException("Database operation failed", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
                logger.debug("Session closed");
            }
        }
    }


    protected <R> R executeInReadOnly(Function<Session, R> operation) {
        Session session = null;

        try {
            session = HibernateUtil.getSessionFactory().openSession();
            return operation.apply(session);

        } catch (Exception e) {
            logger.error("Read operation failed: {}", e.getMessage());
            throw new RuntimeException("Database read operation failed", e);
        } finally {
            if (session != null && session.isOpen()) {
                session.close();
                logger.debug("Session closed");
            }
        }
    }
}
