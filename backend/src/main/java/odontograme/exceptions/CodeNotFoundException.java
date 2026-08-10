package odontograme.exceptions;

/**
 * Created by immari on 1/2/2017.
 */
public class CodeNotFoundException extends RuntimeException {

    public CodeNotFoundException() {
        super("Code not found");
    }

    public CodeNotFoundException(String code) {
        super("Code not found: " + code);
    }
}
