package by.matusevich.user_service;

import by.matusevich.user_service.entity.User;
import by.matusevich.user_service.exception.UserAlreadyExistsException;
import by.matusevich.user_service.exception.UserNotFoundException;
import by.matusevich.user_service.service.UserService;
import by.matusevich.user_service.service.UserServiceImpl;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class UserConsoleApp {

    private static final Logger logger = LogManager.getLogger(UserConsoleApp.class);
    private final UserService userService;
    private final Scanner scanner;

    public UserConsoleApp() {
        this.userService = new UserServiceImpl();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        UserConsoleApp app = new UserConsoleApp();
        app.start();
    }

    public void start() {
        System.out.println("\n=========================================");
        System.out.println("   User Management System (Hibernate)");
        System.out.println("=========================================");

        boolean running = true;

        while (running) {
            displayMainMenu();
            int choice = getIntInput("Выберите опцию: ");

            switch (choice) {
                case 1:
                    createUser();
                    break;
                case 2:
                    viewUser();
                    break;
                case 3:
                    updateUser();
                    break;
                case 4:
                    deleteUser();
                    break;
                case 5:
                    listAllUsers();
                    break;
                case 6:
                    searchUsers();
                    break;
                case 7:
                    showStatistics();
                    break;
                case 0:
                    running = false;
                    System.out.println("До свидания!");
                    break;
                default:
                    System.out.println("Неверный выбор. Попробуйте снова.");
            }
        }

        scanner.close();
    }

    private void displayMainMenu() {
        System.out.println("\n========== ГЛАВНОЕ МЕНЮ ==========");
        System.out.println("1. Создать пользователя");
        System.out.println("2. Просмотреть пользователя");
        System.out.println("3. Обновить пользователя");
        System.out.println("4. Удалить пользователя");
        System.out.println("5. Список всех пользователей");
        System.out.println("6. Поиск пользователей");
        System.out.println("7. Статистика");
        System.out.println("0. Выход");
        System.out.println("===================================");
    }

    private void createUser() {
        System.out.println("\n--- Создание нового пользователя ---");

        try {
            String name = getStringInput("Введите имя: ");
            String email = getStringInput("Введите email: ");
            Integer age = getIntInput("Введите возраст (или 0, если не указывать): ");

            if (age == 0) age = null;

            User user = new User(name, email, age);
            User created = userService.createUser(user);

            System.out.println("\n✓ Пользователь успешно создан!");
            System.out.println(created);

        } catch (UserAlreadyExistsException e) {
            System.out.println("\n✗ Ошибка: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("\n✗ Ошибка валидации: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при создании пользователя: " + e.getMessage());
            logger.error("Error creating user", e);
        }
    }

    private void viewUser() {
        System.out.println("\n--- Просмотр пользователя ---");
        System.out.println("1. По ID");
        System.out.println("2. По email");

        int choice = getIntInput("Выберите опцию: ");

        try {
            Optional<User> userOpt;

            if (choice == 1) {
                Long id = getLongInput("Введите ID: ");
                userOpt = userService.getUserById(id);
            } else if (choice == 2) {
                String email = getStringInput("Введите email: ");
                userOpt = userService.getUserByEmail(email);
            } else {
                System.out.println("Неверный выбор");
                return;
            }

            if (userOpt.isPresent()) {
                System.out.println("\n--- Информация о пользователе ---");
                displayUser(userOpt.get());
            } else {
                System.out.println("\n✗ Пользователь не найден");
            }

        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при поиске: " + e.getMessage());
            logger.error("Error viewing user", e);
        }
    }

    private void updateUser() {
        System.out.println("\n--- Обновление пользователя ---");

        try {
            Long id = getLongInput("Введите ID пользователя: ");
            Optional<User> userOpt = userService.getUserById(id);

            if (!userOpt.isPresent()) {
                System.out.println("\n✗ Пользователь с ID " + id + " не найден");
                return;
            }

            User user = userOpt.get();
            System.out.println("\nТекущая информация:");
            displayUser(user);

            System.out.println("\nЧто вы хотите обновить?");
            System.out.println("1. Имя");
            System.out.println("2. Email");
            System.out.println("3. Возраст");
            System.out.println("4. Всё");

            int choice = getIntInput("Выберите опцию: ");

            switch (choice) {
                case 1:
                    String newName = getStringInput("Введите новое имя: ");
                    user.setName(newName);
                    userService.updateUser(user);
                    System.out.println("\n✓ Имя успешно обновлено!");
                    break;

                case 2:
                    String newEmail = getStringInput("Введите новый email: ");
                    user = userService.updateUserEmail(id, newEmail);
                    System.out.println("\n✓ Email успешно обновлен!");
                    break;

                case 3:
                    Integer newAge = getIntInput("Введите новый возраст (или 0, если не указывать): ");
                    if (newAge == 0) newAge = null;
                    user = userService.updateUserAge(id, newAge);
                    System.out.println("\n✓ Возраст успешно обновлен!");
                    break;

                case 4:
                    String updateName = getStringInput("Введите новое имя: ");
                    String updateEmail = getStringInput("Введите новый email: ");
                    Integer updateAge = getIntInput("Введите новый возраст (или 0, если не указывать): ");

                    user.setName(updateName);
                    user.setEmail(updateEmail);
                    user.setAge(updateAge == 0 ? null : updateAge);
                    user = userService.updateUser(user);
                    System.out.println("\n✓ Данные пользователя успешно обновлены!");
                    break;

                default:
                    System.out.println("Неверный выбор");
                    return;
            }

            System.out.println("\nОбновленная информация:");
            displayUser(user);

        } catch (UserNotFoundException e) {
            System.out.println("\n✗ Ошибка: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("\n✗ Ошибка валидации: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при обновлении: " + e.getMessage());
            logger.error("Error updating user", e);
        }
    }

    private void deleteUser() {
        System.out.println("\n--- Удаление пользователя ---");
        System.out.println("1. По ID");
        System.out.println("2. По email");

        int choice = getIntInput("Выберите опцию: ");

        try {
            boolean deleted;
            String identifier;

            if (choice == 1) {
                Long id = getLongInput("Введите ID: ");
                deleted = userService.deleteUser(id);
                identifier = "ID " + id;
            } else if (choice == 2) {
                String email = getStringInput("Введите email: ");
                deleted = userService.deleteUserByEmail(email);
                identifier = "email " + email;
            } else {
                System.out.println("Неверный выбор");
                return;
            }

            if (deleted) {
                System.out.println("\n✓ Пользователь с " + identifier + " успешно удален");
            } else {
                System.out.println("\n✗ Пользователь с " + identifier + " не найден");
            }

        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при удалении: " + e.getMessage());
            logger.error("Error deleting user", e);
        }
    }

    private void listAllUsers() {
        System.out.println("\n--- Список всех пользователей ---");

        try {
            List<User> users = userService.getAllUsers();

            if (users.isEmpty()) {
                System.out.println("\nНет пользователей в базе данных");
                return;
            }

            System.out.println("\nВсего пользователей: " + users.size());
            System.out.println("\n" + getTableHeader());

            for (User user : users) {
                System.out.println(getUserTableRow(user));
            }

            System.out.println(getTableSeparator());

        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при получении списка: " + e.getMessage());
            logger.error("Error listing users", e);
        }
    }

    private void searchUsers() {
        System.out.println("\n--- Поиск пользователей ---");
        System.out.println("1. По имени");
        System.out.println("2. По возрастному диапазону");
        System.out.println("3. Взрослые пользователи (>= 18 лет)");
        System.out.println("4. Недавние пользователи");

        int choice = getIntInput("Выберите опцию: ");

        try {
            List<User> users = null;

            switch (choice) {
                case 1:
                    String name = getStringInput("Введите имя (или часть): ");
                    users = userService.searchUsersByName(name);
                    System.out.println("\nНайдено пользователей: " + users.size());
                    break;

                case 2:
                    int minAge = getIntInput("Минимальный возраст: ");
                    int maxAge = getIntInput("Максимальный возраст: ");
                    users = userService.getUsersByAgeRange(minAge, maxAge);
                    System.out.println("\nНайдено пользователей: " + users.size());
                    break;

                case 3:
                    users = userService.getAdultUsers();
                    System.out.println("\nВзрослых пользователей: " + users.size());
                    break;

                case 4:
                    int limit = getIntInput("Сколько последних пользователей показать: ");
                    users = userService.getRecentUsers(limit);
                    System.out.println("\nПоследних пользователей: " + users.size());
                    break;

                default:
                    System.out.println("Неверный выбор");
                    return;
            }

            if (users != null && !users.isEmpty()) {
                System.out.println("\n" + getTableHeader());
                for (User user : users) {
                    System.out.println(getUserTableRow(user));
                }
                System.out.println(getTableSeparator());
            } else {
                System.out.println("\nПользователи не найдены");
            }

        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при поиске: " + e.getMessage());
            logger.error("Error searching users", e);
        }
    }


    private void showStatistics() {
        System.out.println("\n--- Статистика ---");

        try {
            long totalUsers = userService.getTotalUserCount();
            double averageAge = userService.getAverageAge();
            int minAge = userService.getMinAge();
            int maxAge = userService.getMaxAge();
            List<User> adultUsers = userService.getAdultUsers();

            System.out.println("\n┌─────────────────────────────────────────┐");
            System.out.println("│           СТАТИСТИКА ПОЛЬЗОВАТЕЛЕЙ        │");
            System.out.println("├─────────────────────────────────────────┤");
            System.out.printf("│ Всего пользователей: %-21d │\n", totalUsers);
            System.out.printf("│ Взрослых пользователей: %-18d │\n", adultUsers.size());
            System.out.printf("│ Детей (до 18 лет): %-24d │\n", totalUsers - adultUsers.size());
            System.out.println("├─────────────────────────────────────────┤");
            System.out.printf("│ Средний возраст: %-26.2f │\n", averageAge);
            System.out.printf("│ Минимальный возраст: %-23d │\n", minAge);
            System.out.printf("│ Максимальный возраст: %-23d │\n", maxAge);
            System.out.println("└─────────────────────────────────────────┘");

        } catch (Exception e) {
            System.out.println("\n✗ Ошибка при получении статистики: " + e.getMessage());
            logger.error("Error showing statistics", e);
        }
    }

    private void displayUser(User user) {
        System.out.println("ID: " + user.getId());
        System.out.println("Имя: " + user.getName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Возраст: " + (user.getAge() != null ? user.getAge() : "Не указан"));
        System.out.println("Дата создания: " + user.getCreatedAt());
    }

    private String getTableHeader() {
        return String.format("┌────┬──────────────────────┬──────────────────────────────┬──────┐\n" +
                "│ ID │ Имя                   │ Email                        │ Возр │\n" +
                "├────┼──────────────────────┼──────────────────────────────┼──────┤");
    }

    private String getUserTableRow(User user) {
        return String.format("│ %-2d │ %-20s │ %-28s │ %-4s │",
                user.getId(),
                truncate(user.getName(), 20),
                truncate(user.getEmail(), 28),
                user.getAge() != null ? user.getAge() : "-");
    }

    private String getTableSeparator() {
        return "└────┴──────────────────────┴──────────────────────────────┴──────┘";
    }

    private String truncate(String str, int length) {
        if (str == null) return "";
        if (str.length() <= length) return str;
        return str.substring(0, length - 3) + "...";
    }

    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Пожалуйста, введите корректное число");
            }
        }
    }

    private long getLongInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                long value = Long.parseLong(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Пожалуйста, введите корректное число");
            }
        }
    }
}
