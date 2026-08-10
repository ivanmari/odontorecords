package odontograme.rest;

import odontograme.SecurityConfig;
import odontograme.patientrecords.Practice;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PracticeController.class)
@Import(SecurityConfig.class)
public class PracticeControllerTest {

    private static final String PATIENT_ID = "507f1f77bcf86cd799439011";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PracticeService practiceService;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("greg:turnquist".getBytes());
    }

    @Test
    public void getPracticesReturnsPageForPatient() throws Exception {
        Practice practice = new Practice(Practice.Code.Extraction, Instant.parse("2017-02-20T09:30:00Z"), 500);
        practice.setPatientId(PATIENT_ID);
        practice.setPieces("18");
        when(practiceService.findByPatientId(anyString(), any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(practice), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/patient/" + PATIENT_ID + "/practices")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].code").value("Extraction"))
                .andExpect(jsonPath("$.content[0].price").value(500))
                .andExpect(jsonPath("$.content[0].pieces").value("18"));
    }

    @Test
    public void addPracticeStampsPatientIdAndReturnsCreatedLocation() throws Exception {
        mockMvc.perform(post("/patient/" + PATIENT_ID + "/practice")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"FillingBack\",\"deliveryDate\":\"2017-01-15T12:00:00Z\","
                                + "\"price\":250,\"affectedPieces\":\"16 o\",\"done\":true}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"));

        ArgumentCaptor<Practice> captor = ArgumentCaptor.forClass(Practice.class);
        verify(practiceService).addPractice(captor.capture());
        Practice saved = captor.getValue();
        assertThat(saved.getPatientId()).isEqualTo(PATIENT_ID);
        assertThat(saved.getCode()).isEqualTo(Practice.Code.FillingBack);
        assertThat(saved.getPieces()).isEqualTo("16 o");
        assertThat(saved.getDeliveryDate()).isEqualTo(Instant.parse("2017-01-15T12:00:00Z"));
        assertThat(saved.getDone()).isTrue();
    }

    @Test
    public void addPracticeRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/patient/" + PATIENT_ID + "/practice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"code\":\"FillingBack\",\"price\":250}"))
                .andExpect(status().isUnauthorized());
    }
}
