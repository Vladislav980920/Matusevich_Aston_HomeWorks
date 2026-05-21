package by.matusevich.user_service.mapper;

import by.matusevich.user_service.dto.UserRequestDto;
import by.matusevich.user_service.dto.UserResponseDto;
import by.matusevich.user_service.entity.User;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class UserMapperManual {

    public UserResponseDto toResponseDto(User user) {
        if (user == null) {
            return null;
        }

        UserResponseDto dto = new UserResponseDto();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());
        dto.setAge(user.getAge());
        dto.setCreatedAt(LocalDateTime.from(user.getCreatedAt()));

        return dto;
    }

    public List<UserResponseDto> toResponseDtoList(List<User> users) {
        if (users == null) {
            return null;
        }

        return users.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }

    public User toEntity(UserRequestDto requestDto) {
        if (requestDto == null) {
            return null;
        }

        User user = new User();
        user.setName(requestDto.getName());
        user.setEmail(requestDto.getEmail());
        user.setAge(requestDto.getAge());
        user.setCreatedAt(LocalDateTime.now());

        return user;
    }

    public void updateEntity(UserRequestDto requestDto, User user) {
        if (requestDto == null || user == null) {
            return;
        }

        user.setName(requestDto.getName());
        user.setEmail(requestDto.getEmail());
        user.setAge(requestDto.getAge());
    }
}