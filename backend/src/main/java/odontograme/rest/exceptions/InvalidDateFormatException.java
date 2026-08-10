package odontograme.rest.exceptions;

public class InvalidDateFormatException extends RuntimeException {

    public static final String MESSAGE = "Invalid date format. Expected ISO-8601.";

    public InvalidDateFormatException() {
        super(MESSAGE);
    }
}
