package odontograme.viewmodel.odontogramview;

import odontograme.patientrecords.Practice;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class SimpleViewModelTest {

    @Test
    public void simpleFaceKeepsNameAndColor() {
        SimpleFace face = new SimpleFace("Oclusal", "red");

        assertThat(face.getName()).isEqualTo("Oclusal");
        assertThat(face.getColor()).isEqualTo("red");
    }

    @Test
    public void simplePracticeTakesCodeFromPracticeAndKeepsGivenColor() {
        Practice practice = new Practice(Practice.Code.RootCanal, Instant.parse("2017-01-15T12:00:00Z"), 300);

        SimplePractice simplePractice = new SimplePractice(practice, "blue");

        assertThat(simplePractice.getCode()).isEqualTo("RootCanal");
        assertThat(simplePractice.getColor()).isEqualTo("blue");
    }
}
