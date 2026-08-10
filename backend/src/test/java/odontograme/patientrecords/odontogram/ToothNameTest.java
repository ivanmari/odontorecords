package odontograme.patientrecords.odontogram;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ToothNameTest {

    @Test
    public void everyToothNameEncodesQuadrantAndOrderAsIsoCode() {
        for (Tooth.ToothName name : Tooth.ToothName.values()) {
            assertThat(name.getQuadrant()).isBetween(1, 4);
            assertThat(name.getOrder()).isBetween(1, 8);
            assertThat(name.toothCode()).isEqualTo(name.getQuadrant() * 10 + name.getOrder());
        }
    }

    @Test
    public void coversTheThirtyTwoPermanentTeeth() {
        assertThat(Tooth.ToothName.values()).hasSize(32);
        assertThat(Tooth.ToothName.CentralIncisive_UpperLeft.toothCode()).isEqualTo(11);
        assertThat(Tooth.ToothName.ThirdMolar_UpperRight.toothCode()).isEqualTo(28);
        assertThat(Tooth.ToothName.FirstMolar_LowerRight.toothCode()).isEqualTo(36);
        assertThat(Tooth.ToothName.ThirdMolar_LowerLeft.toothCode()).isEqualTo(48);
    }

    @Test
    public void toothCodeMatchesToothNumberOfAnEquivalentTooth() {
        Tooth.ToothName name = Tooth.ToothName.SecondPremolar_LowerLeft;

        Tooth tooth = new Tooth(name.getQuadrant(), name.getOrder());

        assertThat(tooth.getToothNumber()).isEqualTo(name.toothCode());
    }
}
