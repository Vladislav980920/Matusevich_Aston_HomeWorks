package by.matusevich.user_service.service;

import by.matusevich.user_service.dto.UserRequestDto;
import by.matusevich.user_service.dto.UserResponseDto;
import by.matusevich.user_service.dto.UserEvent;
import by.matusevich.user_service.entity.User;
import by.matusevich.user_service.exception.DuplicateEmailException;
import by.matusevich.user_service.exception.UserNotFoundException;
import by.matusevich.user_service.mapper.UserMapperManual;
import by.matusevich.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapperManual userMapper;
    private final KafkaProducerService kafkaProducerService;

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {
        log.info("Creating new user with email: {}", requestDto.getEmail());

        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateEmailException("Email " + requestDto.getEmail() + " is already registered");
        }

        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        // Отправляем событие в Kafka
        UserEvent event = new UserEvent(
                savedUser.getEmail(),
                "CREATED",
                LocalDateTime.now(),
                savedUser.getId()
        );
        kafkaProducerService.sendUserEvent(event);

        log.info("User created successfully with ID: {}", savedUser.getId());
        return userMapper.toResponseDto(savedUser);
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        log.debug("Fetching user by ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        return userMapper.toResponseDto(user);
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User with email " + email + " not found"));

        return userMapper.toResponseDto(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        log.debug("Fetching all users");

        return userMapper.toResponseDtoList(userRepository.findAll());
    }

    @Override
    public List<UserResponseDto> searchUsersByName(String name) {
        log.debug("Searching users by name: {}", name);

        return userMapper.toResponseDtoList(userRepository.findByNameContainingIgnoreCase(name));
    }

    @Override
    public List<UserResponseDto> getUsersByAgeRange(int minAge, int maxAge) {
        log.debug("Fetching users by age range: {} - {}", minAge, maxAge);

        return userMapper.toResponseDtoList(userRepository.findByAgeBetween(minAge, maxAge));
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto requestDto) {
        log.info("Updating user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        if (!user.getEmail().equals(requestDto.getEmail()) &&
                userRepository.existsByEmail(requestDto.getEmail())) {
            throw new DuplicateEmailException("Email " + requestDto.getEmail() + " is already taken");
        }

        userMapper.updateEntity(requestDto, user);
        User updatedUser = userRepository.save(user);

        log.info("User updated successfully with ID: {}", id);
        return userMapper.toResponseDto(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User with ID " + id + " not found"));

        String email = user.getEmail();
        Long userId = user.getId();

        userRepository.deleteById(id);

        // Отправляем событие в Kafka
        UserEvent event = new UserEvent(
                email,
                "DELETED",
                LocalDateTime.now(),
                userId
        );
        kafkaProducerService.sendUserEvent(event);

        log.info("User deleted successfully with ID: {}", id);
    }

    @Override
    public boolean existsById(Long id) {
        return userRepository.existsById(id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public long getTotalUserCount() {
        return userRepository.count();
    }

    @Override
    public double getAverageAge() {
        return userRepository.findAll().stream()
                .filter(user -> user.getAge() != null)
                .mapToInt(User::getAge)
                .average()
                .orElse(0.0);
    }
}