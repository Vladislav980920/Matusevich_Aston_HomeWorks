package by.matusevich.user_service.service;

import by.matusevich.user_service.dto.UserRequestDto;
import by.matusevich.user_service.dto.UserResponseDto;

import java.util.List;

public interface UserService {
    UserResponseDto createUser(UserRequestDto requestDto);
    UserResponseDto getUserById(Long id);
    UserResponseDto getUserByEmail(String email);
    List<UserResponseDto> getAllUsers();
    List<UserResponseDto> searchUsersByName(String name);
    List<UserResponseDto> getUsersByAgeRange(int minAge, int maxAge);
    UserResponseDto updateUser(Long id, UserRequestDto requestDto);
    void deleteUser(Long id);
    boolean existsById(Long id);
    boolean existsByEmail(String email);
    long getTotalUserCount();
    double getAverageAge();
}