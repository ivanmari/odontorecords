package odontograme.bookkeeping.exceptions;

public class ChargeIdNotFoundException extends RuntimeException {

    public ChargeIdNotFoundException() {
        super("Charge id not found");
    }

    public ChargeIdNotFoundException(String chargeId) {
        super("Charge id not found: " + chargeId);
    }
}
