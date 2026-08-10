package odontograme.patientrecords.exceptions;

public class PatientIdNotFoundException extends RuntimeException {

    public PatientIdNotFoundException() {
        super("Patient id not found");
    }

    public PatientIdNotFoundException(String patientId) {
        super("Patient id not found: " + patientId);
    }
}
