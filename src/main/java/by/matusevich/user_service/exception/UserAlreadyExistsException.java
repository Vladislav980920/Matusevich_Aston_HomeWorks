package by.matusevich.user_service.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }

    public UserAlreadyExistsException(String email, boolean byEmail) {
        super("User with email " + email + " already exists");
    }
}
