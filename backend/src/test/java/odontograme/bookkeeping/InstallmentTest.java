package odontograme.bookkeeping;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;

public class InstallmentTest {

    @Test
    public void generatesIdAndKeepsPaymentData() {
        Date paymentDay = new Date(1_500_000_000_000L);
        ObjectId chargeId = new ObjectId();

        Installment installment = new Installment(chargeId, paymentDay, 700);

        assertThat(installment.getId()).isNotNull();
        assertThat(installment.getChargeId()).isEqualTo(chargeId);
        assertThat(installment.getPracticeId()).isNull();
        assertThat(installment.getPaymentDay()).isEqualTo(paymentDay);
        assertThat(installment.getAmount()).isEqualTo(700);
    }

    @Test
    public void acceptsStringIdentifiers() {
        String chargeId = new ObjectId().toString();
        String practiceId = new ObjectId().toString();

        Installment installment = new Installment(chargeId, practiceId, new Date(0), 250);

        assertThat(installment.getChargeId()).isEqualTo(new ObjectId(chargeId));
        assertThat(installment.getPracticeId()).isEqualTo(new ObjectId(practiceId));
    }

    @Test
    public void leavesPracticeIdUnsetWhenStringIsMissing() {
        Installment installment = new Installment(new ObjectId().toString(), null, new Date(0), 250);

        assertThat(installment.getPracticeId()).isNull();
    }

    @Test
    public void ignoresBlankIdentifiersOnSetters() {
        Installment installment = new Installment();

        installment.setChargeId("");
        installment.setPracticeId("");
        installment.setChargeId((String) null);
        installment.setPracticeId((String) null);

        assertThat(installment.getChargeId()).isNull();
        assertThat(installment.getPracticeId()).isNull();
    }

    @Test
    public void settersFeedGetters() {
        Installment installment = new Installment();
        ObjectId chargeId = new ObjectId();
        ObjectId practiceId = new ObjectId();
        Date paymentDay = new Date(42);

        installment.setPatientId("patient-1");
        installment.setChargeId(chargeId);
        installment.setPracticeId(practiceId);
        installment.setPaymentDay(paymentDay);
        installment.setAmount(1234);

        assertThat(installment.getPatientId()).isEqualTo("patient-1");
        assertThat(installment.getChargeId()).isEqualTo(chargeId);
        assertThat(installment.getPracticeId()).isEqualTo(practiceId);
        assertThat(installment.getPaymentDay()).isEqualTo(paymentDay);
        assertThat(installment.getAmount()).isEqualTo(1234);
    }
}
