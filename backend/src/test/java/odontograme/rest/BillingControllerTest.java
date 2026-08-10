package odontograme.rest;

import odontograme.SecurityConfig;
import odontograme.bookkeeping.Charge;
import odontograme.bookkeeping.Installment;
import odontograme.bookkeeping.exceptions.InstallmentIdNotFoundException;
import odontograme.bookkeeping.exceptions.InstallmentPresentException;
import odontograme.patientrecords.Patient;
import odontograme.service.AccountService;
import odontograme.service.PatientService;
import org.bson.types.ObjectId;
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

import java.util.Base64;
import java.util.Collections;
import java.util.Date;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BillingController.class)
@Import(SecurityConfig.class)
public class BillingControllerTest {

    private static final String PATIENT_ID = "507f1f77bcf86cd799439011";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PatientService patientService;

    @MockBean
    private AccountService accountService;

    private String authHeader() {
        return "Basic " + Base64.getEncoder().encodeToString("greg:turnquist".getBytes());
    }

    private Patient patientWithAccount(AccountService account) {
        Patient patient = new Patient(new ObjectId(PATIENT_ID), account);
        patient.setDni(27890987);
        return patient;
    }

    @Test
    public void addChargeStampsPatientIdAndReturnsCreated() throws Exception {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));

        mockMvc.perform(post("/patient/" + PATIENT_ID + "/account/charges")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"charge\":1500,\"details\":\"FillingBack\"}"))
                .andExpect(status().isCreated());

        ArgumentCaptor<Charge> captor = ArgumentCaptor.forClass(Charge.class);
        verify(accountService).addCharge(captor.capture());
        assertThat(captor.getValue().getPatientId()).isEqualTo(PATIENT_ID);
        assertThat(captor.getValue().getCharge()).isEqualTo(1500);
    }

    @Test
    public void addChargeReturnsNotFoundForUnknownPatient() throws Exception {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.empty());

        mockMvc.perform(post("/patient/" + PATIENT_ID + "/account/charges")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"charge\":1500}"))
                .andExpect(status().isNotFound());

        verify(accountService, never()).addCharge(any(Charge.class));
    }

    @Test
    public void addChargeRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/patient/" + PATIENT_ID + "/account/charges")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"charge\":1500}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    public void getChargesDelegatesToAccountService() throws Exception {
        Charge charge = new Charge((String) null, new Date(0), 1500, "FillingBack");
        when(accountService.getCharges(anyString(), any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(charge), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/patient/" + PATIENT_ID + "/account/charges")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].charge").value(1500))
                .andExpect(jsonPath("$.content[0].details").value("FillingBack"));
    }

    @Test
    public void delChargeReturnsNoContentWhenRemoved() throws Exception, InstallmentPresentException {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));
        when(accountService.findChargeById("charge-1")).thenReturn(Optional.of(new Charge()));

        mockMvc.perform(delete("/patient/" + PATIENT_ID + "/account/charges/charge-1")
                        .header("Authorization", authHeader()))
                .andExpect(status().isNoContent());

        verify(accountService).removeCharge(any());
    }

    @Test
    public void delChargeReturnsUnprocessableWhenInstallmentsExist() throws Exception, InstallmentPresentException {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));
        doThrow(new InstallmentPresentException()).when(accountService).removeCharge(any());

        mockMvc.perform(delete("/patient/" + PATIENT_ID + "/account/charges/charge-1")
                        .header("Authorization", authHeader()))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    public void addInstallmentReturnsCreatedWithLocation() throws Exception {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));

        mockMvc.perform(post("/patient/" + PATIENT_ID + "/account/installments")
                        .header("Authorization", authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"amount\":700}"))
                .andExpect(status().isCreated())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Location", org.hamcrest.Matchers.endsWith("/27890987")));

        ArgumentCaptor<Installment> captor = ArgumentCaptor.forClass(Installment.class);
        verify(accountService).addInstallment(captor.capture());
        assertThat(captor.getValue().getPatientId()).isEqualTo(PATIENT_ID);
        assertThat(captor.getValue().getAmount()).isEqualTo(700);
    }

    @Test
    public void getInstallmentsDelegatesToAccountService() throws Exception {
        Installment installment = new Installment(new ObjectId(), new Date(0), 700);
        when(accountService.getInstallments(anyString(), any()))
                .thenReturn(new PageImpl<>(Collections.singletonList(installment), PageRequest.of(0, 20), 1));

        mockMvc.perform(get("/patient/" + PATIENT_ID + "/account/installments")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].amount").value(700));
    }

    @Test
    public void delInstallmentReturnsUnprocessableWhenIdIsUnknown() throws Exception, InstallmentIdNotFoundException {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));
        doThrow(new InstallmentIdNotFoundException()).when(accountService).removeInstallment(any());

        mockMvc.perform(delete("/patient/" + PATIENT_ID + "/account/installments/installment-1")
                        .header("Authorization", authHeader()))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    public void delInstallmentReturnsNoContentWhenRemoved() throws Exception, InstallmentIdNotFoundException {
        when(patientService.findByPatientId(PATIENT_ID)).thenReturn(Optional.of(patientWithAccount(accountService)));

        mockMvc.perform(delete("/patient/" + PATIENT_ID + "/account/installments/installment-1")
                        .header("Authorization", authHeader()))
                .andExpect(status().isNoContent());

        verify(accountService).removeInstallment(any());
    }

    @Test
    public void getPatientBalanceReturnsAccountStat() throws Exception {
        when(accountService.getBalance(PATIENT_ID)).thenReturn(-1250);

        mockMvc.perform(get("/patient/" + PATIENT_ID + "/balance")
                        .header("Authorization", authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(-1250));
    }
}
