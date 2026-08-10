package odontograme.rest;

import odontograme.SecurityConfig;
import odontograme.patientrecords.exceptions.PatientIdNotFoundException;
import odontograme.repository.PracticeCodesRepository;
import odontograme.rest.exceptions.ApiExceptionHandler;
import odontograme.service.AccountService;
import odontograme.service.PatientService;
import odontograme.service.PracticeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Base64;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@Import({SecurityConfig.class, ApiExceptionHandler.class})
public class ApiExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @MockBean
    private AccountService accountService;

    @MockBean
    private PracticeService practiceService;

    @MockBean
    private PracticeCodesRepository practiceCodesRepository;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("greg:turnquist".getBytes());
    }

    @Test
    public void missingPatientIsReportedAsNotFound() throws Exception {
        when(patientService.findByPatientId(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(get("/patient/unknown-id").header("Authorization", authHeader()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Patient id not found: unknown-id"));
    }

    @Test
    public void invalidDateIsReportedAsBadRequest() throws Exception {
        mockMvc.perform(put("/patient/1/tooth/11/status")
                        .header("Authorization", authHeader())
                        .param("status", "Healthy")
                        .param("planned", "false")
                        .param("date", "not-a-date"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void databaseFailureIsReportedAsServiceUnavailable() throws Exception {
        doThrow(new DataAccessResourceFailureException("connection lost"))
                .when(patientService).getMouth(anyString());

        mockMvc.perform(get("/patient/1/graphmouth").header("Authorization", authHeader()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Database is unavailable"));
    }

    @Test
    public void serviceLevelNotFoundIsPropagated() throws Exception {
        doThrow(new PatientIdNotFoundException("1")).when(patientService).getMouth("1");

        mockMvc.perform(get("/patient/1/graphmouth").header("Authorization", authHeader()))
                .andExpect(status().isNotFound());
    }
}
