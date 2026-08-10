package odontograme.rest;

import odontograme.SecurityConfig;
import odontograme.bookkeeping.AccountServiceMock;
import odontograme.patientrecords.Patient;
import odontograme.patientrecords.odontogram.Mouth;
import odontograme.patientrecords.odontogram.PracticeServicesMock;
import odontograme.patientrecords.odontogram.Tooth;
import odontograme.patientrecords.odontogram.ToothStatusEvent;
import odontograme.patientrecords.personaldata.Address;
import odontograme.repository.PracticeCodesRepository;
import odontograme.service.AccountService;
import odontograme.service.PatientService;
import odontograme.service.PracticeService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PatientController.class)
@Import(SecurityConfig.class)
public class PatientControllerMockitoTest {

    private static final String PATIENT_ID = "507f1f77bcf86cd799439011";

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

    private String userAuth() {
        return "Basic " + Base64.getEncoder().encodeToString("greg:turnquist".getBytes());
    }

    private String adminAuth() {
        return "Basic " + Base64.getEncoder().encodeToString("ollie:gierke".getBytes());
    }

    private Patient buildPatient() {
        Patient patient = new Patient(new AccountServiceMock(), new PracticeServicesMock());
        patient.setId(PATIENT_ID);
        patient.setDni(27890987);
        patient.setFirstName("Richard");
        patient.setLastName("Kent");
        patient.setSocialSecurityOrg("Swiss Medical");
        patient.setAddress(new Address("Brighton", "Stroudley", "150", "5D"));
        return patient;
    }

    @Test
    public void getAllPatientsReturnsBasicInfoPage() throws Exception {
        when(patientService.findAll(any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(buildPatient()), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/patients").header("Authorization", userAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName").value("Richard Kent"))
                .andExpect(jsonPath("$.content[0].address").value("Stroudley 150, Brighton"))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    public void getAllPatientsRequiresUserRole() throws Exception {
        mockMvc.perform(get("/patients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void getPatientsByLastNameUsesNameQueryParameter() throws Exception {
        when(patientService.findByLastNameLike(eq("Kent"), any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(buildPatient()), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/patient").param("name", "Kent").header("Authorization", userAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].fullName").value("Richard Kent"));
    }

    @Test
    public void getPatientByIdReturnsFullInfo() throws Exception {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(buildPatient()));

        mockMvc.perform(get("/patient/" + PATIENT_ID).header("Authorization", userAuth()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Richard"))
                .andExpect(jsonPath("$.socialSecOrg").value("Swiss Medical"))
                .andExpect(jsonPath("$.city").value("Brighton"));
    }

    @Test
    public void getPatientByIdReturnsNotFoundForUnknownId() throws Exception {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.empty());

        mockMvc.perform(get("/patient/" + PATIENT_ID).header("Authorization", userAuth()))
                .andExpect(status().isNotFound());
    }

    @Test
    public void getPatientGraphicMouthDelegatesToService() throws Exception {
        when(patientService.getMouth(PATIENT_ID)).thenReturn(new Mouth());

        mockMvc.perform(get("/patient/" + PATIENT_ID + "/graphmouth").header("Authorization", userAuth()))
                .andExpect(status().isOk());

        verify(patientService).getMouth(PATIENT_ID);
    }

    @Test
    public void createPatientStoresConvertedPatientAndReturnsLocation() throws Exception {
        mockMvc.perform(post("/patient")
                        .header("Authorization", adminAuth())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"" + PATIENT_ID + "\",\"dni\":27890987,\"firstName\":\"Richard\","
                                + "\"lastName\":\"Kent\",\"socialSecOrg\":\"Swiss Medical\",\"city\":\"Brighton\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", org.hamcrest.Matchers.endsWith("/" + PATIENT_ID)));

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Optional<Patient>> captor = ArgumentCaptor.forClass(Optional.class);
        verify(patientService).addPatient(captor.capture());
        Patient stored = captor.getValue().orElseThrow();
        assertThat(stored.getId()).isEqualTo(PATIENT_ID);
        assertThat(stored.getFirstName()).isEqualTo("Richard");
        assertThat(stored.getSocialSecurityOrg()).isEqualTo("Swiss Medical");
    }

    @Test
    public void updatePatientDelegatesToService() throws Exception {
        mockMvc.perform(put("/patient")
                        .header("Authorization", adminAuth())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"" + PATIENT_ID + "\",\"firstName\":\"Ricardo\",\"lastName\":\"Kent\"}"))
                .andExpect(status().isCreated());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Optional<Patient>> captor = ArgumentCaptor.forClass(Optional.class);
        verify(patientService).updatePatient(captor.capture());
        assertThat(captor.getValue().orElseThrow().getFirstName()).isEqualTo("Ricardo");
    }

    @Test
    public void deletePatientReturnsAccepted() throws Exception {
        mockMvc.perform(delete("/patient/" + PATIENT_ID).header("Authorization", adminAuth()))
                .andExpect(status().isAccepted());

        verify(patientService).deletePatientById(PATIENT_ID);
    }

    @Test
    public void updateToothStatusParsesOptionalDate() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/status")
                        .header("Authorization", adminAuth())
                        .param("status", "Removed")
                        .param("planned", "false")
                        .param("date", "2017-02-20T09:30:00Z"))
                .andExpect(status().isOk());

        verify(patientService).updateToothStatus(PATIENT_ID, 16, Tooth.ToothStatus.Removed, false,
                Instant.parse("2017-02-20T09:30:00Z"));
    }

    @Test
    public void updateToothStatusWithoutDatePassesNull() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/status")
                        .header("Authorization", adminAuth())
                        .param("status", "Healthy")
                        .param("planned", "true"))
                .andExpect(status().isOk());

        verify(patientService).updateToothStatus(PATIENT_ID, 16, Tooth.ToothStatus.Healthy, true, null);
    }

    @Test
    public void updateToothStatusRejectsMalformedDate() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/status")
                        .header("Authorization", adminAuth())
                        .param("status", "Healthy")
                        .param("planned", "true")
                        .param("date", "20-02-2017"))
                .andExpect(status().isBadRequest());

        verify(patientService, never()).updateToothStatus(anyString(), org.mockito.ArgumentMatchers.anyInt(),
                any(), org.mockito.ArgumentMatchers.anyBoolean(), any());
    }

    @Test
    public void updateToothFaceStatusRejectsMalformedDate() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/face/Oclusal")
                        .header("Authorization", adminAuth())
                        .param("filled", "true")
                        .param("planned", "false")
                        .param("date", "not-a-date"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void updateToothFaceStatusDelegatesToService() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/face/Oclusal")
                        .header("Authorization", adminAuth())
                        .param("filled", "true")
                        .param("planned", "false")
                        .param("date", "2017-02-20T09:30:00Z"))
                .andExpect(status().isOk());

        verify(patientService).updateToothFaceStatus(PATIENT_ID, 16, "Oclusal", true, false,
                Instant.parse("2017-02-20T09:30:00Z"));
    }

    @Test
    public void updateToothFacesStatusForwardsEventList() throws Exception {
        mockMvc.perform(put("/patient/" + PATIENT_ID + "/tooth/16/faces")
                        .header("Authorization", adminAuth())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[{\"face\":\"Oclusal\",\"toothId\":16,\"filled\":true,\"planned\":false}]"))
                .andExpect(status().isOk());

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<ToothStatusEvent>> captor = ArgumentCaptor.forClass(List.class);
        verify(patientService).updateToothFacesStatus(eq(PATIENT_ID), eq(16), captor.capture());
        assertThat(captor.getValue()).hasSize(1);
    }
}
