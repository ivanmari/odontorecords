package odontograme.viewmodel.patientrecordview;

import odontograme.patientrecords.Practice;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

public class PracticeRestTest {

    @Test
    public void buildsRestViewFromPractice() {
        Practice practice = new Practice(Practice.Code.FillingBack, Instant.parse("2017-01-15T12:00:00Z"), 250);
        practice.setPatientId("patient-1");
        practice.setComments("upper left molar");

        PracticeRest rest = new PracticeRest(practice);

        assertThat(rest.getPatientId()).isEqualTo("patient-1");
        assertThat(rest.getCode()).isEqualTo("FillingBack");
        assertThat(rest.getDeliveryDate()).isEqualTo("2017-01-15T12:00:00Z");
        assertThat(rest.getPrice()).isEqualTo(250);
        assertThat(rest.getComments()).isEqualTo("upper left molar");
    }

    @Test
    public void buildsDonePracticeFromRestPayload() {
        PracticeRest rest = new PracticeRest();
        rest.setPatientId("patient-1");
        rest.setCode("Extraction");
        rest.setDeliveryDate("2017-02-20T09:30:00Z");
        rest.setPrice(500);
        rest.setComments("removed");
        rest.setAffectedPieces("18");
        rest.setDone(true);

        Practice practice = rest.getPractice();

        assertThat(practice.getPatientId()).isEqualTo("patient-1");
        assertThat(practice.getCode()).isEqualTo(Practice.Code.Extraction);
        assertThat(practice.getDeliveryDate()).isEqualTo(Instant.parse("2017-02-20T09:30:00Z"));
        assertThat(practice.getPrice()).isEqualTo(500);
        assertThat(practice.getComments()).isEqualTo("removed");
        assertThat(practice.getPieces()).isEqualTo("18");
        assertThat(practice.getDone()).isTrue();
        assertThat(practice.getPreexisting()).isFalse();
    }

    @Test
    public void buildsPlannedPracticeWhenDeliveryDateIsEmpty() {
        PracticeRest rest = new PracticeRest();
        rest.setCode("Crown");
        rest.setDeliveryDate("");
        rest.setPrice(800);
        rest.setAffectedPieces("24");

        Practice practice = rest.getPractice();

        assertThat(practice.getDeliveryDate()).isEqualTo(Instant.MAX);
        assertThat(practice.getDone()).isFalse();
        assertThat(practice.isPlanned()).isTrue();
    }

    @Test
    public void buildsPreexistingPracticeWithoutPrice() {
        PracticeRest rest = new PracticeRest();
        rest.setCode("Implant");
        rest.setPrice(900);
        rest.setAffectedPieces("34");
        rest.setPreexisting(true);

        Practice practice = rest.getPractice();

        assertThat(rest.getPreexisting()).isTrue();
        assertThat(practice.isPreexisting()).isTrue();
        assertThat(practice.getDeliveryDate()).isEqualTo(Instant.EPOCH);
        assertThat(practice.getPrice()).isZero();
        assertThat(practice.getDone()).isFalse();
    }
}
