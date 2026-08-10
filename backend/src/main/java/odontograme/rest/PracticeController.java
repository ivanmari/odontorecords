package odontograme.rest;

import odontograme.patientrecords.Practice;
import odontograme.rest.support.ResourceLocations;
import odontograme.service.PracticeService;
import odontograme.viewmodel.patientrecordview.PracticeRest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin
@RestController
public class PracticeController {
    @Autowired
    private PracticeService practiceService;

    @RequestMapping(value = "/patient/{patientId}/practices", method = RequestMethod.GET)
    Page<Practice> getPractices(Pageable pageable, @PathVariable String patientId) {
        return practiceService.findByPatientId(patientId, pageable);
    }

    @RequestMapping(value = "/patient/{patientId}/practice", method = RequestMethod.POST)
    ResponseEntity<?> addPractice(@PathVariable String patientId, @RequestBody PracticeRest input) {

        input.setPatientId(patientId);
        Practice practice = input.getPractice();
        practiceService.addPractice(practice);

        if (practice.getId() != null) {
            return ResourceLocations.created(practice.getId());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

}
