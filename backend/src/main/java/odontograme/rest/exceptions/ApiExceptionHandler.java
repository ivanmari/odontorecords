package odontograme.rest.exceptions;

import odontograme.bookkeeping.exceptions.ChargeIdNotFoundException;
import odontograme.bookkeeping.exceptions.InstallmentIdNotFoundException;
import odontograme.bookkeeping.exceptions.InstallmentPresentException;
import odontograme.exceptions.CodeNotFoundException;
import odontograme.patientrecords.exceptions.InvalidToothIdException;
import odontograme.patientrecords.exceptions.PatientIdNotFoundException;
import odontograme.patientrecords.exceptions.PracticeIdNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;

/**
 * Translates domain and unexpected exceptions into consistent HTTP responses so that
 * failures reach the client instead of being swallowed or reported as success.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler({PatientIdNotFoundException.class, PracticeIdNotFoundException.class,
            ChargeIdNotFoundException.class, InstallmentIdNotFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(RuntimeException e) {
        log.info("Resource not found: {}", e.getMessage());
        return build(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler({InvalidInputException.class, InvalidToothIdException.class, CodeNotFoundException.class,
            DateTimeParseException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiError> handleBadRequest(RuntimeException e) {
        log.info("Rejected invalid request: {}", e.getMessage());
        return build(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(InstallmentPresentException.class)
    public ResponseEntity<ApiError> handleUnprocessable(InstallmentPresentException e) {
        log.info("Rejected request: {}", e.getMessage());
        return build(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ApiError> handleDataAccess(DataAccessException e) {
        log.error("Database access failure", e);
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Database is unavailable");
    }

    /**
     * Security failures are handled by the security filter chain; rethrow so the
     * configured 401/403 responses are preserved instead of becoming a 500.
     */
    @ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
    public void rethrowSecurityException(RuntimeException e) {
        throw e;
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleUnexpected(Exception e) {
        log.error("Unhandled exception while processing request", e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected server error");
    }

    private ResponseEntity<ApiError> build(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(new ApiError(status.value(), status.getReasonPhrase(), message));
    }
}
