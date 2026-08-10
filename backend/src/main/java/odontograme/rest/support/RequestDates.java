package odontograme.rest.support;

import odontograme.rest.exceptions.InvalidDateFormatException;

import java.time.Instant;

/**
 * Parsing of the optional ISO-8601 dates accepted as request parameters.
 */
public final class RequestDates {

    private RequestDates() {
    }

    /**
     * @return the parsed instant, or {@code null} when no date was supplied.
     * @throws InvalidDateFormatException when the date is not ISO-8601.
     */
    public static Instant parseOptionalInstant(String date) {
        if (date == null || date.isEmpty()) {
            return null;
        }
        try {
            return Instant.parse(date);
        } catch (Exception e) {
            throw new InvalidDateFormatException();
        }
    }
}
