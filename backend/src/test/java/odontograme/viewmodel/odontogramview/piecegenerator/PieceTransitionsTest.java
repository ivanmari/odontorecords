package odontograme.viewmodel.odontogramview.piecegenerator;

import odontograme.patientrecords.Practice;
import odontograme.patientrecords.odontogram.Tooth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Covers the piece state machine: how each graphic piece reacts to a practice applied on its position.
 */
public class PieceTransitionsTest {

    private static final int POSITION = 16;

    private MouthGraphic mouthGraphic;

    @BeforeEach
    public void setup() {
        mouthGraphic = mock(MouthGraphic.class);
    }

    private Practice practice(Practice.Code code, String pieces) {
        Practice practice = new Practice(code, Instant.parse("2017-05-03T10:00:00Z"), 100);
        practice.setPieces(pieces);
        return practice;
    }

    @Test
    public void healthyBecomesFilledOnFilling() {
        new Healthy(mouthGraphic).accept(practice(Practice.Code.FillingFront, "16 o"), POSITION);
        new Healthy(mouthGraphic).accept(practice(Practice.Code.FillingBack, "16 o"), POSITION);

        verify(mouthGraphic, org.mockito.Mockito.times(2)).setPiece(any(Filled.class), eq(POSITION));
    }

    @Test
    public void healthyBecomesRemovedOnExtraction() {
        new Healthy(mouthGraphic).accept(practice(Practice.Code.Extraction, "16"), POSITION);

        verify(mouthGraphic).setPiece(any(Removed.class), eq(POSITION));
    }

    @Test
    public void healthyIgnoresUnrelatedPractices() {
        new Healthy(mouthGraphic).accept(practice(Practice.Code.Cleaning, "16"), POSITION);

        verifyNoInteractions(mouthGraphic);
    }

    @Test
    public void removedBecomesImplantOnImplantOnly() {
        Removed removed = new Removed(mouthGraphic);

        removed.accept(practice(Practice.Code.Extraction, "16"), POSITION);
        verifyNoInteractions(mouthGraphic);

        removed.accept(practice(Practice.Code.Implant, "16"), POSITION);
        verify(mouthGraphic).setPiece(any(Implant.class), eq(POSITION));
        assertThat(removed.getPieceCode()).isEqualTo("RM");
        assertThat(removed.getColor()).isNull();
    }

    @Test
    public void implantOnlyReactsToExtraction() {
        Implant implant = new Implant(mouthGraphic);

        implant.accept(practice(Practice.Code.Crown, "16"), POSITION);
        verifyNoInteractions(mouthGraphic);

        implant.accept(practice(Practice.Code.Extraction, "16"), POSITION);
        verify(mouthGraphic).setPiece(any(Removed.class), eq(POSITION));
        assertThat(implant.getPieceCode()).isEqualTo("IM");
    }

    @Test
    public void bridgeOnlyReactsToExtraction() {
        Bridge bridge = new Bridge(mouthGraphic);

        bridge.accept(practice(Practice.Code.Implant, "16"), POSITION);
        verifyNoInteractions(mouthGraphic);

        bridge.accept(practice(Practice.Code.Extraction, "16"), POSITION);
        verify(mouthGraphic).setPiece(any(Removed.class), eq(POSITION));
        assertThat(bridge.getPieceCode()).isEqualTo("BR");
    }

    @Test
    public void crownBecomesRemovedOrImplant() {
        new Crown(mouthGraphic).accept(practice(Practice.Code.Extraction, "16"), POSITION);
        verify(mouthGraphic).setPiece(any(Removed.class), eq(POSITION));

        Crown crown = new Crown(mouthGraphic);
        crown.accept(practice(Practice.Code.Implant, "16"), POSITION);
        verify(mouthGraphic).setPiece(any(Implant.class), eq(POSITION));

        crown.accept(practice(Practice.Code.Cleaning, "16"), POSITION);
        verify(mouthGraphic, never()).setPiece(any(Bridge.class), eq(POSITION));
        assertThat(crown.getPieceCode()).isEqualTo("CR");
    }

    @Test
    public void filledStartsWithAllFacesWhite() {
        Filled filled = new Filled(mouthGraphic);

        assertThat(filled.getFaces()).containsOnlyKeys(Tooth.ToothFaceName.values());
        assertThat(filled.getFaces().values()).containsOnly(Tooth.ToothFaceColor.White);
        assertThat(filled.getPieceCode()).isNull();
        assertThat(filled.getColor()).isNull();
    }

    @Test
    public void filledPaintsAffectedFacesRedWhenPracticeIsDone() {
        Filled filled = new Filled(mouthGraphic);

        filled.accept(practice(Practice.Code.FillingFront, "16 o:m"), POSITION);

        assertThat(filled.getFaces().get(Tooth.ToothFaceName.Oclusal)).isEqualTo(Tooth.ToothFaceColor.Red);
        assertThat(filled.getFaces().get(Tooth.ToothFaceName.Mesial)).isEqualTo(Tooth.ToothFaceColor.Red);
        assertThat(filled.getFaces().get(Tooth.ToothFaceName.Distal)).isEqualTo(Tooth.ToothFaceColor.White);
    }

    @Test
    public void filledPaintsAffectedFacesBlueWhenPracticeIsPlanned() {
        Filled filled = new Filled(mouthGraphic);
        Practice planned = new Practice(Practice.Code.FillingBack, null, 100, false);
        planned.setPieces("16 v");
        assertThat(planned.isPlanned()).isTrue();

        filled.accept(planned, POSITION);

        assertThat(filled.getFaces().get(Tooth.ToothFaceName.Vestibular)).isEqualTo(Tooth.ToothFaceColor.Blue);
    }

    @Test
    public void filledBecomesRemovedOnExtraction() {
        Filled filled = new Filled(mouthGraphic);

        filled.accept(practice(Practice.Code.Extraction, "16"), POSITION);

        verify(mouthGraphic).setPiece(any(Removed.class), eq(POSITION));
        assertThat(filled.getFaces().values()).containsOnly(Tooth.ToothFaceColor.White);
    }

    @Test
    public void mouthGraphicStartsWithEveryToothHealthyAndAcceptsReplacements() {
        MouthGraphic graphic = new MouthGraphic();

        graphic.setPiece(new Implant(graphic), 16);
        graphic.applyPractices(Collections.singletonList(practice(Practice.Code.Extraction, "16")));

        assertThat(graphic.getPermanentSimplePieces()).isEmpty();
        assertThat(graphic.getTemporarySimplePieces()).isEmpty();
    }
}
