package odontograme.patientrecords.exceptions;

public class InvalidToothIdException extends RuntimeException {

    public InvalidToothIdException(int toothId, Throwable cause) {
        super("Invalid tooth id: " + toothId, cause);
    }
}
