package odontograme.service.odontogram;

import odontograme.patientrecords.odontogram.Tooth;
import odontograme.patientrecords.odontogram.ToothFace;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Mutations applied to a tooth when replaying practices and status events over an odontogram.
 */
public final class ToothStateChanges {

    /**
     * Statuses that make the faces of a tooth meaningless, so they are reset.
     */
    private static final Set<Tooth.ToothStatus> FACE_CLEARING_STATUSES =
            EnumSet.of(Tooth.ToothStatus.Removed, Tooth.ToothStatus.Implant, Tooth.ToothStatus.Crown);

    /**
     * Statuses a tooth can have to still accept a filling.
     */
    private static final Set<Tooth.ToothStatus> FILLABLE_STATUSES =
            EnumSet.of(Tooth.ToothStatus.Healthy, Tooth.ToothStatus.Caries, Tooth.ToothStatus.Filling);

    private ToothStateChanges() {
    }

    public static void applyStatus(Tooth tooth, Tooth.ToothStatus status, boolean planned) {
        tooth.setStatus(status);
        tooth.setPlanned(planned);
        if (FACE_CLEARING_STATUSES.contains(status)) {
            clearFaces(tooth);
        }
    }

    /**
     * Fills the given faces, leaving the tooth untouched when its status does not accept fillings.
     */
    public static void applyFilling(Tooth tooth, List<Tooth.ToothFaceName> faceNames, boolean filled, boolean planned) {
        if (!FILLABLE_STATUSES.contains(tooth.getStatus())) {
            return;
        }
        tooth.setStatus(Tooth.ToothStatus.Filling);
        for (Tooth.ToothFaceName faceName : faceNames) {
            ToothFace face = tooth.getFace(faceName);
            face.setFilled(filled);
            face.setPlanned(planned);
        }
    }

    public static void clearFaces(Tooth tooth) {
        for (ToothFace face : tooth.getFaces()) {
            face.setFilled(false);
            face.setPlanned(false);
        }
    }
}
