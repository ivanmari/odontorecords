package odontograme.patientrecords.exceptions;

public class PracticeIdNotFoundException extends RuntimeException {

    public PracticeIdNotFoundException() {
        super("Practice id not found");
    }

    public PracticeIdNotFoundException(String practiceId) {
        super("Practice id not found: " + practiceId);
    }
}
