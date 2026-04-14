package by.matusevich.user_service.dao;

import by.matusevich.user_service.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserDAO {

    User save(User user);

    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    List<User> findAll();
    List<User> findByName(String name);
    List<User> findByAgeBetween(int minAge, int maxAge);

    User update(User user);

    boolean deleteById(Long id);
    boolean delete(User user);

    boolean existsById(Long id);
    boolean existsByEmail(String email);
    long count();
}
