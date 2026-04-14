package by.matusevich.user_service.service;

import by.matusevich.user_service.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    User createUser(User user);

    Optional<User> getUserById(Long id);
    Optional<User> getUserByEmail(String email);
    List<User> getAllUsers();
    List<User> searchUsersByName(String name);
    List<User> getUsersByAgeRange(int minAge, int maxAge);


    User updateUser(User user);
    User updateUserEmail(Long id, String newEmail);
    User updateUserAge(Long id, Integer age);


    boolean deleteUser(Long id);
    boolean deleteUserByEmail(String email);


    boolean isUserExists(Long id);
    boolean isEmailTaken(String email);
    long getTotalUserCount();
    List<User> getAdultUsers(); // Возраст >= 18
    List<User> getRecentUsers(int limit);


    double getAverageAge();
    int getMinAge();
    int getMaxAge();
}