package by.matusevich.user_service.service;

import by.matusevich.user_service.dao.UserDAO;
import by.matusevich.user_service.service.UserDAOImpl;
import by.matusevich.user_service.entity.User;
import by.matusevich.user_service.entity.UserValidator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class UserServiceImpl implements UserService {

    private static final Logger logger = LogManager.getLogger(UserServiceImpl.class);
    private final UserDAO userDAO;

    public UserServiceImpl() {
        this.userDAO = new UserDAOImpl();
    }

    public UserServiceImpl(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    @Override
    public User createUser(User user) {
        logger.info("Creating new user: {}", user.getEmail());

        try {
            validateUserForCreation(user);
            User created = userDAO.save(user);
            logger.info("User created successfully with ID: {}", created.getId());

            return created;

        } catch (Exception e) {
            logger.error("Failed to create user: {}", e.getMessage());
            throw new RuntimeException("Failed to create user: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<User> getUserById(Long id) {
        logger.debug("Retrieving user by ID: {}", id);

        if (id == null || id <= 0) {
            logger.warn("Invalid user ID: {}", id);
            return Optional.empty();
        }

        return userDAO.findById(id);
    }

    @Override
    public Optional<User> getUserByEmail(String email) {
        logger.debug("Retrieving user by email: {}", email);

        if (email == null || email.trim().isEmpty()) {
            logger.warn("Invalid email: {}", email);
            return Optional.empty();
        }

        return userDAO.findByEmail(email);
    }

    @Override
    public List<User> getAllUsers() {
        logger.debug("Retrieving all users");

        List<User> users = userDAO.findAll();
        logger.info("Retrieved {} users", users.size());

        return users;
    }

    @Override
    public List<User> searchUsersByName(String name) {
        logger.debug("Searching users by name: {}", name);

        if (name == null || name.trim().isEmpty()) {
            logger.warn("Empty search name provided");
            return Collections.emptyList();
        }

        List<User> users = userDAO.findByName(name);
        logger.info("Found {} users matching name: {}", users.size(), name);

        return users;
    }

    @Override
    public List<User> getUsersByAgeRange(int minAge, int maxAge) {
        logger.debug("Retrieving users by age range: {} - {}", minAge, maxAge);

        if (minAge < 0 || maxAge < minAge) {
            logger.warn("Invalid age range: min={}, max={}", minAge, maxAge);
            return Collections.emptyList();
        }

        List<User> users = userDAO.findByAgeBetween(minAge, maxAge);
        logger.info("Found {} users in age range {} - {}", users.size(), minAge, maxAge);

        return users;
    }

    @Override
    public User updateUser(User user) {
        logger.info("Updating user with ID: {}", user.getId());

        try {
            if (!userDAO.existsById(user.getId())) {
                throw new RuntimeException("User with ID " + user.getId() + " does not exist");
            }

            UserValidator.validate(user);

            User updated = userDAO.update(user);
            logger.info("User updated successfully: {}", updated.getId());

            return updated;

        } catch (Exception e) {
            logger.error("Failed to update user: {}", e.getMessage());
            throw new RuntimeException("Failed to update user: " + e.getMessage(), e);
        }
    }

    @Override
    public User updateUserEmail(Long id, String newEmail) {
        logger.info("Updating email for user ID: {}", id);

        try {
            Optional<User> userOpt = getUserById(id);
            if (!userOpt.isPresent()) {
                throw new RuntimeException("User with ID " + id + " not found");
            }

            UserValidator.validateEmail(newEmail);

            if (isEmailTaken(newEmail)) {
                throw new RuntimeException("Email " + newEmail + " is already taken");
            }

            User user = userOpt.get();
            user.setEmail(newEmail);

            User updated = userDAO.update(user);
            logger.info("Email updated successfully for user ID: {}", id);

            return updated;

        } catch (Exception e) {
            logger.error("Failed to update email: {}", e.getMessage());
            throw new RuntimeException("Failed to update email: " + e.getMessage(), e);
        }
    }

    @Override
    public User updateUserAge(Long id, Integer age) {
        logger.info("Updating age for user ID: {}", id);

        try {
            Optional<User> userOpt = getUserById(id);
            if (!userOpt.isPresent()) {
                throw new RuntimeException("User with ID " + id + " not found");
            }

            UserValidator.validateAge(age);

            User user = userOpt.get();
            user.setAge(age);

            User updated = userDAO.update(user);
            logger.info("Age updated successfully for user ID: {}", id);

            return updated;

        } catch (Exception e) {
            logger.error("Failed to update age: {}", e.getMessage());
            throw new RuntimeException("Failed to update age: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteUser(Long id) {
        logger.info("Deleting user with ID: {}", id);

        try {
            boolean deleted = userDAO.deleteById(id);
            if (deleted) {
                logger.info("User deleted successfully: {}", id);
            } else {
                logger.warn("User not found for deletion: {}", id);
            }
            return deleted;

        } catch (Exception e) {
            logger.error("Failed to delete user: {}", e.getMessage());
            throw new RuntimeException("Failed to delete user: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean deleteUserByEmail(String email) {
        logger.info("Deleting user by email: {}", email);

        try {
            Optional<User> userOpt = getUserByEmail(email);
            if (userOpt.isPresent()) {
                return deleteUser(userOpt.get().getId());
            }
            logger.warn("User not found with email: {}", email);
            return false;

        } catch (Exception e) {
            logger.error("Failed to delete user by email: {}", e.getMessage());
            throw new RuntimeException("Failed to delete user by email: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean isUserExists(Long id) {
        if (id == null || id <= 0) {
            return false;
        }
        return userDAO.existsById(id);
    }

    @Override
    public boolean isEmailTaken(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return userDAO.existsByEmail(email);
    }

    @Override
    public long getTotalUserCount() {
        return userDAO.count();
    }

    @Override
    public List<User> getAdultUsers() {
        logger.debug("Retrieving adult users (age >= 18)");

        List<User> allUsers = getAllUsers();
        List<User> adults = allUsers.stream()
                .filter(user -> user.getAge() != null && user.getAge() >= 18)
                .collect(Collectors.toList());

        logger.info("Found {} adult users out of {}", adults.size(), allUsers.size());
        return adults;
    }

    @Override
    public List<User> getRecentUsers(int limit) {
        logger.debug("Retrieving {} recent users", limit);

        if (limit <= 0) {
            logger.warn("Invalid limit: {}, using default 10", limit);
            limit = 10;
        }

        List<User> allUsers = getAllUsers();
        return allUsers.stream()
                .sorted((u1, u2) -> u2.getCreatedAt().compareTo(u1.getCreatedAt()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    @Override
    public double getAverageAge() {
        logger.debug("Calculating average age of users");

        List<User> users = getAllUsers();
        if (users.isEmpty()) {
            return 0.0;
        }

        double average = users.stream()
                .filter(user -> user.getAge() != null)
                .mapToInt(User::getAge)
                .average()
                .orElse(0.0);

        logger.info("Average age: {}", average);
        return average;
    }

    @Override
    public int getMinAge() {
        logger.debug("Finding minimum age among users");

        List<User> users = getAllUsers();
        return users.stream()
                .filter(user -> user.getAge() != null)
                .mapToInt(User::getAge)
                .min()
                .orElse(0);
    }

    @Override
    public int getMaxAge() {
        logger.debug("Finding maximum age among users");

        List<User> users = getAllUsers();
        return users.stream()
                .filter(user -> user.getAge() != null)
                .mapToInt(User::getAge)
                .max()
                .orElse(0);
    }


    private void validateUserForCreation(User user) {

        if (isEmailTaken(user.getEmail())) {
            throw new RuntimeException("Email " + user.getEmail() + " is already registered");
        }

        if (user.getAge() != null && user.getAge() < 13) {
            logger.warn("User age {} is below 13, which may violate data protection laws", user.getAge());

        }
    }
}