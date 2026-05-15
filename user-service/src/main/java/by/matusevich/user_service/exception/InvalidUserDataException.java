package by.matusevich.user_service.exception;

public class InvalidUserDataException extends RuntimeException {

    public InvalidUserDataException(String message) {
        super(message);
    }

    public InvalidUserDataException(String field, String value) {
        super("Invalid " + field + ": " + value);
    }
}
