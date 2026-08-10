package odontograme.rest;

import odontograme.service.AccountService;
import odontograme.service.PatientService;
import odontograme.patientrecords.exceptions.PatientIdNotFoundException;
import odontograme.patientrecords.Patient;
import odontograme.patientrecords.odontogram.Mouth;
import odontograme.patientrecords.odontogram.Tooth;
import odontograme.patientrecords.odontogram.ToothStatusEvent;
import odontograme.repository.PracticeCodesRepository;
import odontograme.rest.exceptions.InvalidDateFormatException;
import odontograme.rest.support.RequestDates;
import odontograme.rest.support.ResourceLocations;
import odontograme.service.PracticeService;
import odontograme.viewmodel.patientrecordview.PatientBasicInfo;
import odontograme.viewmodel.patientrecordview.PatientFullInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Created by immari on 9/15/2016.
 */

@CrossOrigin
@RestController
class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private PracticeService practiceService;

    @Autowired
    private PracticeCodesRepository practiceCodesRepository;

    @RequestMapping(value = "/patients", method = RequestMethod.GET)
    public Page<PatientBasicInfo> getAllPatients(Pageable pageable) {
        return toBasicInfoPage(patientService.findAll(pageable), pageable);
    }

    @RequestMapping(value = "/patient", method = RequestMethod.GET)
    public Page<PatientBasicInfo> getPatientsByLastName(@RequestParam(value="name", defaultValue="") String name, Pageable pageable) {
        return toBasicInfoPage(patientService.findByLastNameLike(name, pageable), pageable);
    }

    private Page<PatientBasicInfo> toBasicInfoPage(Page<Patient> patients, Pageable pageable) {
        List<PatientBasicInfo> basicInfo = patients.getContent().stream().map(PatientBasicInfo::new).collect(Collectors.toList());
        return new PageImpl<>(basicInfo, pageable, patients.getTotalElements());
    }

    @RequestMapping(value = "/patient/{id}", method = RequestMethod.GET)
    public PatientFullInfo getPatientById(@PathVariable String id) {
        return patientService.findByPatientId(id).map(PatientFullInfo::new).orElseThrow(PatientIdNotFoundException::new);
    }


    @RequestMapping(value = "/patient/{id}/graphmouth", method = RequestMethod.GET)
    public Mouth getPatientGraphicMouth(@PathVariable String id, @RequestParam(value="closingDate", defaultValue="") String closingDateStr, @RequestParam(value="healthProvider", defaultValue="Generic") String healthProvider){
        return patientService.getMouth(id);
    }


    @RequestMapping(value = "/patient/{patientId}", method = RequestMethod.DELETE)
    ResponseEntity<?> delPatient(@PathVariable String patientId) {

        patientService.deletePatientById(patientId);

        return ResponseEntity.accepted().build();
    }

    @RequestMapping(value = "/patient", method = RequestMethod.POST)
    ResponseEntity<?> createPatientInfo(@RequestBody PatientFullInfo patientFullInfo) {
        ResponseEntity responseEntity = ResponseEntity.noContent().build();

        if (patientFullInfo != null) {
            patientService.addPatient(patientFullInfo.getPatient(accountService,practiceService));

            responseEntity = ResourceLocations.created(patientFullInfo.getId());
        }
        return responseEntity;
    }

    @RequestMapping(value = "/patient", method = RequestMethod.PUT)
    ResponseEntity<?> updateContactPatientInfo(@RequestBody PatientFullInfo patientFullInfo) {
        ResponseEntity responseEntity = ResponseEntity.noContent().build();

        if (patientFullInfo != null) {
            patientService.updatePatient(patientFullInfo.getPatient(accountService, practiceService));

            responseEntity = ResourceLocations.created(patientFullInfo.getId());
        }
        return responseEntity;
    }

    @RequestMapping(value = "/patient/{patientId}/tooth/{toothId}/status", method = RequestMethod.PUT)
    public ResponseEntity<?> updateToothStatus(@PathVariable String patientId, @PathVariable int toothId, @RequestParam Tooth.ToothStatus status, @RequestParam boolean planned, @RequestParam(required = false) String date) {
        Instant instant = RequestDates.parseOptionalInstant(date);
        patientService.updateToothStatus(patientId, toothId, status, planned, instant);
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "/patient/{patientId}/tooth/{toothId}/face/{faceName}", method = RequestMethod.PUT)
    public ResponseEntity<?> updateToothFaceStatus(@PathVariable String patientId, @PathVariable int toothId, @PathVariable String faceName, @RequestParam boolean filled, @RequestParam boolean planned, @RequestParam(required = false) String date) {
        Instant instant = RequestDates.parseOptionalInstant(date);
        patientService.updateToothFaceStatus(patientId, toothId, faceName, filled, planned, instant);
        return ResponseEntity.ok().build();
    }

    @RequestMapping(value = "/patient/{patientId}/tooth/{toothId}/faces", method = RequestMethod.PUT)
    public ResponseEntity<?> updateToothFacesStatus(@PathVariable String patientId, @PathVariable int toothId, @RequestBody List<ToothStatusEvent> events) {
        patientService.updateToothFacesStatus(patientId, toothId, events);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(InvalidDateFormatException.class)
    public ResponseEntity<String> handleInvalidDateFormat(InvalidDateFormatException e) {
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    public void setPracticeCodesRepository(PracticeCodesRepository practiceCodesRepository) {
        this.practiceCodesRepository = practiceCodesRepository;
    }
}
