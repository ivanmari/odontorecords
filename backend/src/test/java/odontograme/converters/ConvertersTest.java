package odontograme.converters;

import odontograme.patientrecords.odontogram.Tooth;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.format.DateTimeParseException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class ConvertersTest {

    @Test
    public void instantConverterParsesIsoDateTime() {
        InstantConverter converter = new InstantConverter();

        assertThat(converter.convert("2017-01-15T12:00:00Z")).isEqualTo(Instant.parse("2017-01-15T12:00:00Z"));
    }

    @Test
    public void instantConverterRejectsMalformedDate() {
        InstantConverter converter = new InstantConverter();

        assertThatThrownBy(() -> converter.convert("15/01/2017")).isInstanceOf(DateTimeParseException.class);
    }

    @Test
    public void toothStatusConverterParsesEveryStatus() {
        ToothStatusConverter converter = new ToothStatusConverter();

        for (Tooth.ToothStatus status : Tooth.ToothStatus.values()) {
            assertThat(converter.convert(status.name())).isEqualTo(status);
        }
    }

    @Test
    public void toothStatusConverterRejectsUnknownStatus() {
        ToothStatusConverter converter = new ToothStatusConverter();

        assertThatThrownBy(() -> converter.convert("Rotten")).isInstanceOf(IllegalArgumentException.class);
    }
}
