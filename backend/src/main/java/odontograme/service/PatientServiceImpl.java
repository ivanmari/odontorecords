package odontograme.service;

import odontograme.patientrecords.Practice;
import odontograme.patientrecords.exceptions.InvalidToothIdException;
import odontograme.patientrecords.exceptions.PatientIdNotFoundException;
import odontograme.patientrecords.Patient;
import odontograme.patientrecords.odontogram.Mouth;
import odontograme.patientrecords.odontogram.Tooth;
import odontograme.patientrecords.odontogram.ToothFace;
import odontograme.patientrecords.odontogram.ToothStatusEvent;
import odontograme.repository.*;
import odontograme.rest.exceptions.InvalidInputException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.security.InvalidKeyException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PatientServiceImpl implements PatientService {

    private static final Logger log = LoggerFactory.getLogger(PatientServiceImpl.class);

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AccountService accountService;

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private PracticeRepository practiceRepository;

    @Autowired
    private PracticeCodesRepository practiceCodesRepository;

    private void injectServices(Patient patient) {
        patient.setAccount(accountService);
        patient.setPractices(practiceService);
    }

    public Page<Patient> findAll(Pageable p)
    {
        Page<Patient> patients = patientRepository.findAll(p);
        patients.forEach(this::injectServices);
        return patients;
    }

    @Override
    public Page<Patient> findByFirstName(String firstName, Pageable pageable) {
        Page<Patient> patients = patientRepository.findByFirstName(firstName, pageable);
        patients.forEach(this::injectServices);
        return patients;
    }

    @Override
    public Page<Patient> findByLastNameLike(String lastName, Pageable pageable) {
        Page<Patient> patients = patientRepository.findByLastNameLike(lastName, pageable);
        patients.forEach(this::injectServices);
        return patients;
    }

    @Override
    public Optional<Patient> findByPatientId(String id) {
        return patientRepository.findById(id).map(patient -> {
            injectServices(patient);
            return patient;
        });
    }

    @Override
    public void addPatient(Optional<Patient> patient) {
        patientRepository.save(patient.orElseThrow(() -> new InvalidInputException("Patient data is missing from the request")));
    }

    @Override
    public void deletePatientById(String id) throws PatientIdNotFoundException {
        if(patientRepository.existsById(id))
        {
            patientRepository.deleteById(id);
        }
        else
        {
            throw new PatientIdNotFoundException();
        }
    }

    @Override
    public void updatePatient(Optional<Patient> patient) {
        Patient p = patient.orElseThrow(() -> new InvalidInputException("Patient data is missing from the request"));
        Patient existingPatient = patientRepository.findById(p.getIdStr())
                .orElseThrow(() -> new PatientIdNotFoundException(p.getIdStr()));

        existingPatient.setDni(p.getDni());
        existingPatient.setFirstName(p.getFirstName());
        existingPatient.setLastName(p.getLastName());
        p.getAddress().ifPresent(existingPatient::setAddress);
        existingPatient.setSocialSecurityOrg(p.getSocialSecurityOrg());
        existingPatient.setSocialId(p.getSocialId());
        existingPatient.setBirthday(p.getBirthday());
        existingPatient.setGender(p.getGender());
        existingPatient.setPhone(p.getPhone());
        existingPatient.setComments(p.getComments());
        existingPatient.setFirstVisit(p.getFirstVisit());

        patientRepository.save(existingPatient);
    }

    @Override
    public void updateToothStatus(String patientId, int toothId, Tooth.ToothStatus status, boolean planned, Instant date) {
        Patient patient = findPatientOrThrow(patientId);
        if (date == null) {
            // Legacy behavior: update current mouth state directly
            Tooth tooth = getToothOrThrow(patient.getMouth(), toothId);
            tooth.setStatus(status);
            tooth.setPlanned(planned);
        } else {
            patient.getStatusHistory().add(new ToothStatusEvent(date, toothId, status, planned));
        }
        patientRepository.save(patient);
    }

    @Override
    public void updateToothFacesStatus(String patientId, int toothId, List<ToothStatusEvent> events) {
        Patient patient = findPatientOrThrow(patientId);
        patient.getStatusHistory().addAll(events);
        patientRepository.save(patient);
    }

    @Override
    public void updateToothFaceStatus(String patientId, int toothId, String faceName, boolean filled, boolean planned, Instant date) {
        Patient patient = findPatientOrThrow(patientId);
        Tooth.ToothFaceName faceEnum = parseFaceName(faceName);
        if (date == null) {
            // Legacy behavior
            Tooth tooth = getToothOrThrow(patient.getMouth(), toothId);
            ToothFace face = tooth.getFace(faceEnum);
            face.setFilled(filled);
            face.setPlanned(planned);
        } else {
            patient.getStatusHistory().add(new ToothStatusEvent(date, toothId, faceEnum, filled, planned));
        }
        patientRepository.save(patient);
    }

    private Patient findPatientOrThrow(String patientId) {
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new PatientIdNotFoundException(patientId));
    }

    private Tooth getToothOrThrow(Mouth mouth, int toothId) {
        try {
            return mouth.getToothByID(toothId);
        } catch (InvalidKeyException e) {
            throw new InvalidToothIdException(toothId, e);
        }
    }

    private Tooth.ToothFaceName parseFaceName(String faceName) {
        try {
            return Tooth.ToothFaceName.valueOf(faceName);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidInputException("Invalid tooth face name: " + faceName, e);
        }
    }

    @Override
    public Mouth getMouth(String patientId) {
        Patient patient = patientRepository.findById(patientId).orElseThrow(PatientIdNotFoundException::new);
        Mouth mouth = patient.getMouth(); // Maintain backward compatibility with legacy statuses

        List<Practice> practices = practiceRepository.findByPatientId(patientId, Pageable.unpaged()).getContent();
        List<ToothStatusEvent> statusEvents = patient.getStatusHistory();

        List<TimelineEventEntry> timeline = new ArrayList<>();
        for (Practice p : practices) {
            timeline.add(new TimelineEventEntry(p.getDeliveryDate(), p));
        }
        for (ToothStatusEvent s : statusEvents) {
            timeline.add(new TimelineEventEntry(s.getDate(), s));
        }

        timeline.sort(Comparator.comparing(e -> e.date != null ? e.date : Instant.EPOCH));

        for (TimelineEventEntry te : timeline) {
            if (te.event instanceof Practice) {
                applyPracticeToMouth(mouth, (Practice) te.event);
            } else if (te.event instanceof ToothStatusEvent) {
                applyStatusEventToMouth(mouth, (ToothStatusEvent) te.event);
            }
        }

        return mouth;
    }

    private static class TimelineEventEntry {
        Instant date;
        Object event;
        TimelineEventEntry(Instant date, Object event) {
            this.date = date;
            this.event = event;
        }
    }

    private void applyStatusEventToMouth(Mouth mouth, ToothStatusEvent event) {
        try {
            Tooth tooth = mouth.getToothByID(event.getToothId());

            if (event.getStatus() != null) {
                tooth.setStatus(event.getStatus());
                tooth.setPlanned(event.isPlanned());
                if (event.getStatus() == Tooth.ToothStatus.Removed ||
                    event.getStatus() == Tooth.ToothStatus.Implant ||
                    event.getStatus() == Tooth.ToothStatus.Crown) {
                    clearFaces(tooth);
                }
            } else if (event.getFace() != null) {
                if (tooth.getStatus() == Tooth.ToothStatus.Healthy ||
                    tooth.getStatus() == Tooth.ToothStatus.Caries ||
                    tooth.getStatus() == Tooth.ToothStatus.Filling) {
                    tooth.setStatus(Tooth.ToothStatus.Filling);
                    ToothFace face = tooth.getFace(event.getFace());
                    face.setFilled(event.getFilled());
                    face.setPlanned(event.isPlanned());
                }
            }
        } catch (InvalidKeyException e) {
            // Stored history may reference teeth that are not part of this mouth; skip the
            // event so the rest of the odontogram can still be rebuilt, but make it visible.
            log.warn("Skipping status event with unknown tooth id {}", event.getToothId(), e);
        }
    }

    private void applyPracticeToMouth(Mouth mouth, Practice practice) {
        java.util.List<Practice.AffectedPiece> affectedPieces = practice.getAffectedPiecesList();
        for (Practice.AffectedPiece ap : affectedPieces) {
            try {
                Tooth tooth = mouth.getToothByID(ap.toothNumber);
                boolean isPlanned = practice.isPlanned();

                switch (practice.getCode()) {
                    case Extraction:
                        tooth.setStatus(Tooth.ToothStatus.Removed);
                        tooth.setPlanned(isPlanned);
                        clearFaces(tooth);
                        break;
                    case Implant:
                        tooth.setStatus(Tooth.ToothStatus.Implant);
                        tooth.setPlanned(isPlanned);
                        clearFaces(tooth);
                        break;
                    case Crown:
                        tooth.setStatus(Tooth.ToothStatus.Crown);
                        tooth.setPlanned(isPlanned);
                        clearFaces(tooth);
                        break;
                    case FillingFront:
                    case FillingBack:
                        if (tooth.getStatus() == Tooth.ToothStatus.Healthy ||
                            tooth.getStatus() == Tooth.ToothStatus.Caries ||
                            tooth.getStatus() == Tooth.ToothStatus.Filling) {
                            tooth.setStatus(Tooth.ToothStatus.Filling);
                            for (Tooth.ToothFaceName faceName : ap.faces) {
                                ToothFace face = tooth.getFace(faceName);
                                face.setFilled(true);
                                face.setPlanned(isPlanned);
                            }
                        }
                        break;
                    case Bridge:
                        if (ap.bridgeStatus != null) {
                            tooth.setStatus(ap.bridgeStatus);
                            tooth.setPlanned(isPlanned);
                        }
                        break;
                    default:
                        // Other practices like Cleaning or RootCanal don't necessarily change the tooth status in the odontogram for now
                        break;
                }
            } catch (InvalidKeyException e) {
                log.warn("Skipping practice {} for unknown tooth id {}", practice.getId(), ap.toothNumber, e);
            }
        }
    }

    private void clearFaces(Tooth tooth) {
        for (ToothFace face : tooth.getFaces()) {
            face.setFilled(false);
            face.setPlanned(false);
        }
    }
}
