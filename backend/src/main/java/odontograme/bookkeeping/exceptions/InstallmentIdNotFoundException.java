package odontograme.bookkeeping.exceptions;

public class InstallmentIdNotFoundException extends RuntimeException {

    public InstallmentIdNotFoundException() {
        super("Installment id not found");
    }

    public InstallmentIdNotFoundException(String installmentId) {
        super("Installment id not found: " + installmentId);
    }
}
