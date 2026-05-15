package controller;

import by.matusevich.user_service.controller.UserController;
import by.matusevich.user_service.dto.UserRequestDto;
import by.matusevich.user_service.dto.UserResponseDto;
import by.matusevich.user_service.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    private UserResponseDto createResponseDto(Long id, String name, String email, Integer age) {
        UserResponseDto dto = new UserResponseDto();
        dto.setId(id);
        dto.setName(name);
        dto.setEmail(email);
        dto.setAge(age);
        dto.setCreatedAt(LocalDate.from(LocalDateTime.now()));
        return dto;
    }

    @Test
    void createUser_ShouldReturnCreatedUser() throws Exception {
        UserRequestDto requestDto = new UserRequestDto("John Doe", "john@test.com", 25);
        UserResponseDto responseDto = createResponseDto(1L, "John Doe", "john@test.com", 25);

        when(userService.createUser(any(UserRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John Doe")))
                .andExpect(jsonPath("$.email", is("john@test.com")));

        verify(userService, times(1)).createUser(any(UserRequestDto.class));
    }

    @Test
    void createUser_WithInvalidData_ShouldReturnBadRequest() throws Exception {
        UserRequestDto requestDto = new UserRequestDto("", "invalid-email", -5);

        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).createUser(any());
    }

    @Test
    void getUserById_ShouldReturnUser() throws Exception {
        UserResponseDto responseDto = createResponseDto(1L, "John Doe", "john@test.com", 25);

        when(userService.getUserById(1L)).thenReturn(responseDto);

        mockMvc.perform(get("/api/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.name", is("John Doe")));
    }

    @Test
    void getUserByEmail_ShouldReturnUser() throws Exception {
        UserResponseDto responseDto = createResponseDto(1L, "John Doe", "john@test.com", 25);

        when(userService.getUserByEmail("john@test.com")).thenReturn(responseDto);

        mockMvc.perform(get("/api/users/email/{email}", "john@test.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email", is("john@test.com")));
    }

    @Test
    void getAllUsers_ShouldReturnListOfUsers() throws Exception {
        List<UserResponseDto> users = Arrays.asList(
                createResponseDto(1L, "User1", "user1@test.com", 20),
                createResponseDto(2L, "User2", "user2@test.com", 25)
        );

        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name", is("User1")))
                .andExpect(jsonPath("$[1].name", is("User2")));
    }

    @Test
    void searchUsersByName_ShouldReturnMatchingUsers() throws Exception {
        List<UserResponseDto> users = Arrays.asList(
                createResponseDto(1L, "John Doe", "john@test.com", 25)
        );

        when(userService.searchUsersByName("John")).thenReturn(users);

        mockMvc.perform(get("/api/users/search")
                        .param("name", "John"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name", is("John Doe")));
    }

    @Test
    void getUsersByAgeRange_ShouldReturnFilteredUsers() throws Exception {
        List<UserResponseDto> users = Arrays.asList(
                createResponseDto(1L, "User1", "user1@test.com", 25),
                createResponseDto(2L, "User2", "user2@test.com", 30)
        );

        when(userService.getUsersByAgeRange(20, 30)).thenReturn(users);

        mockMvc.perform(get("/api/users/search")
                        .param("minAge", "20")
                        .param("maxAge", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void updateUser_ShouldReturnUpdatedUser() throws Exception {
        UserRequestDto requestDto = new UserRequestDto("Updated Name", "updated@test.com", 30);
        UserResponseDto responseDto = createResponseDto(1L, "Updated Name", "updated@test.com", 30);

        when(userService.updateUser(eq(1L), any(UserRequestDto.class))).thenReturn(responseDto);

        mockMvc.perform(put("/api/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Updated Name")))
                .andExpect(jsonPath("$.email", is("updated@test.com")));
    }

    @Test
    void deleteUser_ShouldReturnNoContent() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/users/{id}", 1L))
                .andExpect(status().isNoContent());

        verify(userService, times(1)).deleteUser(1L);
    }

    @Test
    void getTotalCount_ShouldReturnCount() throws Exception {
        when(userService.getTotalUserCount()).thenReturn(10L);

        mockMvc.perform(get("/api/users/stats/count"))
                .andExpect(status().isOk())
                .andExpect(content().string("10"));
    }

    @Test
    void getAverageAge_ShouldReturnAverage() throws Exception {
        when(userService.getAverageAge()).thenReturn(28.5);

        mockMvc.perform(get("/api/users/stats/average-age"))
                .andExpect(status().isOk())
                .andExpect(content().string("28.5"));
    }
}