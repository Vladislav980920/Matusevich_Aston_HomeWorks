
import by.matusevich.user_service.dao.UserDAO;
import by.matusevich.user_service.entity.User;
import by.matusevich.user_service.service.UserDAOImpl;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UserDAOImplTest {

    private static UserDAO userDAO;
    private static Long testUserId;

    @BeforeAll
    static void setUp() {
        userDAO = new UserDAOImpl();
        System.out.println("=== Starting UserDAOImpl Tests ===");
    }

    @Test
    @Order(1)
    void testSaveUser() {
        System.out.println("\n1. Testing SAVE user...");

        User user = new User("Test User", "test@example.com", 25);
        User saved = userDAO.save(user);

        assertNotNull(saved, "Saved user should not be null");
        assertNotNull(saved.getId(), "User ID should be generated");
        assertEquals("test@example.com", saved.getEmail(), "Email should match");
        assertEquals("Test User", saved.getName(), "Name should match");
        assertEquals(25, saved.getAge(), "Age should match");

        testUserId = saved.getId();
        System.out.println("✓ User saved successfully with ID: " + testUserId);
    }

    @Test
    @Order(2)
    void testFindById() {
        System.out.println("\n2. Testing FIND BY ID...");

        assertNotNull(testUserId, "Test user ID should not be null");

        Optional<User> user = userDAO.findById(testUserId);

        assertTrue(user.isPresent(), "User should be found by ID");
        assertEquals("Test User", user.get().getName(), "Name should match");
        assertEquals("test@example.com", user.get().getEmail(), "Email should match");

        System.out.println("✓ User found: " + user.get().getName());
    }

    @Test
    @Order(3)
    void testFindByEmail() {
        System.out.println("\n3. Testing FIND BY EMAIL...");

        Optional<User> user = userDAO.findByEmail("test@example.com");

        assertTrue(user.isPresent(), "User should be found by email");
        assertEquals(testUserId, user.get().getId(), "ID should match");

        System.out.println("✓ User found by email");
    }

    @Test
    @Order(4)
    void testFindAll() {
        System.out.println("\n4. Testing FIND ALL users...");

        List<User> users = userDAO.findAll();

        assertNotNull(users, "Users list should not be null");
        assertFalse(users.isEmpty(), "Users list should not be empty");
        assertTrue(users.size() >= 1, "Should have at least 1 user");

        System.out.println("✓ Total users found: " + users.size());
    }

    @Test
    @Order(5)
    void testUpdateUser() {
        System.out.println("\n5. Testing UPDATE user...");

        Optional<User> userOpt = userDAO.findById(testUserId);
        assertTrue(userOpt.isPresent(), "User should exist before update");

        User user = userOpt.get();
        user.setName("Updated Name");
        user.setAge(26);

        User updated = userDAO.update(user);

        assertNotNull(updated, "Updated user should not be null");
        assertEquals("Updated Name", updated.getName(), "Name should be updated");
        assertEquals(26, updated.getAge(), "Age should be updated");
        assertEquals(testUserId, updated.getId(), "ID should remain the same");

        System.out.println("✓ User updated successfully");
    }

    @Test
    @Order(6)
    void testExistsById() {
        System.out.println("\n6. Testing EXISTS BY ID...");

        boolean exists = userDAO.existsById(testUserId);
        assertTrue(exists, "User should exist by ID");

        boolean notExists = userDAO.existsById(99999L);
        assertFalse(notExists, "Non-existent user should not exist");

        System.out.println("✓ Existence check passed");
    }

    @Test
    @Order(7)
    void testFindByName() {
        System.out.println("\n7. Testing FIND BY NAME...");

        List<User> users = userDAO.findByName("Updated");

        assertNotNull(users, "Users list should not be null");
        assertFalse(users.isEmpty(), "Should find at least one user");
        assertTrue(users.stream().anyMatch(u -> u.getName().contains("Updated")),
                "Should find user with updated name");

        System.out.println("✓ Found " + users.size() + " users by name");
    }

    @Test
    @Order(8)
    void testFindByAgeBetween() {
        System.out.println("\n8. Testing FIND BY AGE BETWEEN...");

        List<User> users = userDAO.findByAgeBetween(20, 30);

        assertNotNull(users, "Users list should not be null");

        System.out.println("✓ Found " + users.size() + " users in age range 20-30");
    }

    @Test
    @Order(9)
    void testCount() {
        System.out.println("\n9. Testing COUNT users...");

        long count = userDAO.count();

        assertTrue(count > 0, "Count should be greater than 0");

        System.out.println("✓ Total users count: " + count);
    }

    @Test
    @Order(10)
    void testDeleteUser() {
        System.out.println("\n10. Testing DELETE user...");

        boolean deleted = userDAO.deleteById(testUserId);
        assertTrue(deleted, "User should be deleted successfully");

        Optional<User> user = userDAO.findById(testUserId);
        assertFalse(user.isPresent(), "User should not exist after deletion");

        System.out.println("✓ User deleted successfully");
    }

    @Test
    @Order(11)
    void testCreateDuplicateEmail() {
        System.out.println("\n11. Testing DUPLICATE EMAIL validation...");

        User duplicateUser = new User("Another User", "test@example.com", 30);

        Exception exception = assertThrows(RuntimeException.class, () -> {
            userDAO.save(duplicateUser);
        });

        assertTrue(exception.getMessage().contains("already exists"),
                "Should throw exception for duplicate email");

        System.out.println("✓ Duplicate email validation works");
    }

    @Test
    @Order(12)
    void testCreateUserWithInvalidData() {
        System.out.println("\n12. Testing INVALID DATA validation...");

        User invalidUser = new User("", "invalid", null);

        Exception exception = assertThrows(IllegalArgumentException.class, () -> {
            userDAO.save(invalidUser);
        });

        assertNotNull(exception, "Should throw exception for invalid data");

        System.out.println("✓ Invalid data validation works");
    }
}