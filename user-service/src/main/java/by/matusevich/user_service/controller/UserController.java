package by.matusevich.user_service.controller;

import by.matusevich.user_service.assembler.UserModelAssembler;
import by.matusevich.user_service.dto.UserRequestDto;
import by.matusevich.user_service.dto.UserResponseDto;
import by.matusevich.user_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "API для управления пользователями")
public class UserController {

    private final UserService userService;
    private final UserModelAssembler userModelAssembler;

    @PostMapping
    @Operation(summary = "Создать нового пользователя", description = "Создает нового пользователя и возвращает его с HATEOAS ссылками")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Неверные входные данные"),
            @ApiResponse(responseCode = "409", description = "Email уже существует")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Данные для создания пользователя",
            required = true,
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            value = "{\"name\":\"Иван Петров\",\"email\":\"ivan@example.com\",\"age\":25}"
                    )
            )
    )
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@Valid @RequestBody UserRequestDto requestDto) {
        UserResponseDto createdUser = userService.createUser(requestDto);
        EntityModel<UserResponseDto> userModel = userModelAssembler.toModel(createdUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(userModel);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Получить пользователя по ID", description = "Возвращает пользователя по указанному ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<EntityModel<UserResponseDto>> getUserById(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable Long id) {
        UserResponseDto user = userService.getUserById(id);
        EntityModel<UserResponseDto> userModel = userModelAssembler.toModel(user);
        return ResponseEntity.ok(userModel);
    }

    @GetMapping
    @Operation(summary = "Получить всех пользователей", description = "Возвращает список всех пользователей с HATEOAS ссылками")
    @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен")
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> getAllUsers() {
        List<EntityModel<UserResponseDto>> users = userService.getAllUsers().stream()
                .map(userModelAssembler::toModel)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<UserResponseDto>> collectionModel = CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel(),
                linkTo(methodOn(UserController.class).createUser(null)).withRel("create")
        );

        return ResponseEntity.ok(collectionModel);
    }

    @GetMapping("/search/name")
    @Operation(summary = "Поиск пользователей по имени", description = "Ищет пользователей по части имени")
    @ApiResponse(responseCode = "200", description = "Результаты поиска")
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> searchUsersByName(
            @Parameter(description = "Имя или часть имени", required = true, example = "Иван")
            @RequestParam String name) {
        List<EntityModel<UserResponseDto>> users = userService.searchUsersByName(name).stream()
                .map(userModelAssembler::toModel)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<UserResponseDto>> collectionModel = CollectionModel.of(users,
                linkTo(methodOn(UserController.class).searchUsersByName(name)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users")
        );

        return ResponseEntity.ok(collectionModel);
    }

    @GetMapping("/search/age")
    @Operation(summary = "Поиск пользователей по возрасту", description = "Ищет пользователей в указанном возрастном диапазоне")
    @ApiResponse(responseCode = "200", description = "Результаты поиска")
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> getUsersByAgeRange(
            @Parameter(description = "Минимальный возраст", required = true, example = "20")
            @RequestParam int minAge,
            @Parameter(description = "Максимальный возраст", required = true, example = "30")
            @RequestParam int maxAge) {
        List<EntityModel<UserResponseDto>> users = userService.getUsersByAgeRange(minAge, maxAge).stream()
                .map(userModelAssembler::toModel)
                .collect(Collectors.toList());

        CollectionModel<EntityModel<UserResponseDto>> collectionModel = CollectionModel.of(users,
                linkTo(methodOn(UserController.class).getUsersByAgeRange(minAge, maxAge)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users")
        );

        return ResponseEntity.ok(collectionModel);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Обновить пользователя", description = "Обновляет данные существующего пользователя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Пользователь успешно обновлен"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден"),
            @ApiResponse(responseCode = "409", description = "Email уже используется другим пользователем")
    })
    public ResponseEntity<EntityModel<UserResponseDto>> updateUser(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable Long id,
            @Valid @RequestBody UserRequestDto requestDto) {
        UserResponseDto updatedUser = userService.updateUser(id, requestDto);
        EntityModel<UserResponseDto> userModel = userModelAssembler.toModel(updatedUser);
        return ResponseEntity.ok(userModel);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя по указанному ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID пользователя", required = true, example = "1")
            @PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats/count")
    @Operation(summary = "Получить количество пользователей", description = "Возвращает общее количество пользователей")
    @ApiResponse(responseCode = "200", description = "Количество успешно получено")
    public ResponseEntity<Long> getTotalCount() {
        return ResponseEntity.ok(userService.getTotalUserCount());
    }

    @GetMapping("/stats/average-age")
    @Operation(summary = "Получить средний возраст", description = "Возвращает средний возраст всех пользователей")
    @ApiResponse(responseCode = "200", description = "Средний возраст успешно вычислен")
    public ResponseEntity<Double> getAverageAge() {
        return ResponseEntity.ok(userService.getAverageAge());
    }
}