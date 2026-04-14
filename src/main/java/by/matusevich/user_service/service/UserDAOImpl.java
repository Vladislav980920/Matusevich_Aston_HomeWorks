package by.matusevich.user_service.service;

import by.matusevich.user_service.dao.BaseDAO;
import by.matusevich.user_service.dao.UserDAO;
import by.matusevich.user_service.entity.User;
import by.matusevich.user_service.entity.UserValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.query.Query;

import javax.persistence.NoResultException;
import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class UserDAOImpl extends BaseDAO implements UserDAO {

    private static final Logger logger = LogManager.getLogger(UserDAOImpl.class);

    @Override
    public User save(User user) {
        logger.info("Saving user: {}", user.getEmail());

        UserValidator.validate(user);

        if (existsByEmail(user.getEmail())) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists");
        }

        return executeInTransactionWithResult(session -> {
            session.persist(user);
            session.flush(); // Принудительно выполняем SQL, чтобы получить ID
            logger.info("User saved successfully with ID: {}", user.getId());
            return user;
        });
    }

    @Override
    public Optional<User> findById(Long id) {
        logger.debug("Finding user by ID: {}", id);

        return executeInReadOnly(session -> {
            User user = session.get(User.class, id);
            return Optional.ofNullable(user);
        });
    }

    @Override
    public Optional<User> findByEmail(String email) {
        logger.debug("Finding user by email: {}", email);

        return executeInReadOnly(session -> {
            try {
                Query<User> query = session.createQuery(
                        "FROM User WHERE email = :email", User.class);
                query.setParameter("email", email);
                User user = query.getSingleResult();
                return Optional.of(user);
            } catch (NoResultException e) {
                logger.debug("No user found with email: {}", email);
                return Optional.empty();
            }
        });
    }

    @Override
    public List<User> findAll() {
        logger.debug("Finding all users");

        return executeInReadOnly(session -> {
            Query<User> query = session.createQuery("FROM User ORDER BY id", User.class);
            List<User> users = query.getResultList();
            logger.debug("Found {} users", users.size());
            return users;
        });
    }

    @Override
    public List<User> findByName(String name) {
        logger.debug("Finding users by name: {}", name);

        return executeInReadOnly(session -> {
            Query<User> query = session.createQuery(
                    "FROM User WHERE LOWER(name) LIKE :name ORDER BY name", User.class);
            query.setParameter("name", "%" + name.toLowerCase() + "%");
            List<User> users = query.getResultList();
            logger.debug("Found {} users with name containing '{}'", users.size(), name);
            return users;
        });
    }

    @Override
    public List<User> findByAgeBetween(int minAge, int maxAge) {
        logger.debug("Finding users between ages {} and {}", minAge, maxAge);

        return executeInReadOnly(session -> {
            Query<User> query = session.createQuery(
                    "FROM User WHERE age BETWEEN :minAge AND :maxAge ORDER BY age", User.class);
            query.setParameter("minAge", minAge);
            query.setParameter("maxAge", maxAge);
            List<User> users = query.getResultList();
            logger.debug("Found {} users between ages {} and {}", users.size(), minAge, maxAge);
            return users;
        });
    }

    @Override
    public User update(User user) {
        logger.info("Updating user with ID: {}", user.getId());

        UserValidator.validate(user);

        return executeInTransactionWithResult(session -> {
            if ((user.getId() == null) || !existsById(user.getId())) {
                throw new RuntimeException("User with ID " + user.getId() + " does not exist");
            }

            Optional<User> existingUser = findByEmail(user.getEmail());
            if (existingUser.isPresent() && !existingUser.get().getId().equals(user.getId())) {
                throw new RuntimeException("Email " + user.getEmail() + " is already used by another user");
            }

            User merged = (User) session.merge(user);
            session.flush();
            logger.info("User updated successfully: {}", merged);
            return merged;
        });
    }

    @Override
    public boolean deleteById(Long id) {
        logger.info("Deleting user by ID: {}", id);

        return executeInTransactionWithResult(session -> {
            User user = session.get(User.class, id);
            if (user != null) {
                session.remove(user);
                session.flush();
                logger.info("User deleted successfully: {}", user);
                return true;
            }
            logger.warn("User with ID {} not found for deletion", id);
            return false;
        });
    }

    @Override
    public boolean delete(User user) {
        if (user == null || user.getId() == null) {
            logger.warn("Cannot delete null user or user without ID");
            return false;
        }
        return deleteById(user.getId());
    }

    @Override
    public boolean existsById(Long id) {
        logger.debug("Checking existence of user by ID: {}", id);

        return executeInReadOnly(session -> {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(id) FROM User WHERE id = :id", Long.class);
            query.setParameter("id", id);
            Long count = query.getSingleResult();
            return count > 0;
        });
    }

    @Override
    public boolean existsByEmail(String email) {
        logger.debug("Checking existence of user by email: {}", email);

        return executeInReadOnly(session -> {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(id) FROM User WHERE email = :email", Long.class);
            query.setParameter("email", email);
            Long count = query.getSingleResult();
            return count > 0;
        });
    }

    @Override
    public long count() {
        logger.debug("Counting total users");

        return executeInReadOnly(session -> {
            Query<Long> query = session.createQuery(
                    "SELECT COUNT(id) FROM User", Long.class);
            Long count = query.getSingleResult();
            logger.debug("Total users count: {}", count);
            return count;
        });
    }


    public List<User> findByNameAndEmail(String name, String email) {
        logger.debug("Finding user by name and email");

        return executeInReadOnly(session -> {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<User> cr = cb.createQuery(User.class);
            Root<User> root = cr.from(User.class);

            cr.select(root).where(
                    cb.and(
                            cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"),
                            cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%")
                    )
            );

            Query<User> query = session.createQuery(cr);
            return query.getResultList();
        });
    }

    public List<User> findRecentUsers(int limit) {
        logger.debug("Finding {} recent users", limit);

        return executeInReadOnly(session -> {
            Query<User> query = session.createQuery(
                    "FROM User ORDER BY createdAt DESC", User.class);
            query.setMaxResults(limit);
            return query.getResultList();
        });
    }
}
