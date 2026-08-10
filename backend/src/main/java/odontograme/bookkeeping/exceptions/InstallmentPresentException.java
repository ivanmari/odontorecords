package odontograme.bookkeeping.exceptions;

/**
 * Created by immari on 2/9/2017.
 */
public class InstallmentPresentException extends RuntimeException {

    public InstallmentPresentException() {
        super("Charge cannot be removed while installments are associated with it");
    }

    public InstallmentPresentException(String chargeId) {
        super("Charge " + chargeId + " cannot be removed while installments are associated with it");
    }
}
