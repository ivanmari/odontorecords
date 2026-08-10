package odontograme.viewmodel.patientrecordview;

import odontograme.bookkeeping.AccountServiceMock;
import odontograme.patientrecords.Patient;
import odontograme.patientrecords.odontogram.PracticeServicesMock;
import odontograme.patientrecords.personaldata.Address;
import odontograme.service.AccountService;
import odontograme.service.PracticeService;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

public class PatientFullInfoTest {

    private final AccountService accountService = new AccountServiceMock();
    private final PracticeService practiceService = new PracticeServicesMock();

    private Patient buildPatient() {
        Patient patient = new Patient(accountService, practiceService);
        patient.setDni(27890987);
        patient.setFirstName("Richard");
        patient.setLastName("Kent");
        patient.setGender("M");
        patient.setSocialSecurityOrg("Swiss Medical");
        patient.setSocialId("123456");
        patient.setBirthday(Instant.parse("1980-05-04T00:00:00Z"));
        patient.setFirstVisit(Instant.parse("2016-11-09T10:15:30Z"));
        patient.setPhone("555-1234");
        patient.setComments("Allergic to penicillin");

        Address address = new Address();
        address.setCity("Brighton");
        address.setStreet("Stroudley");
        address.setNumber("150");
        address.setApartment("5D");
        patient.setAddress(address);

        return patient;
    }

    @Test
    public void copiesEveryFieldFromPatient() {
        Patient patient = buildPatient();

        PatientFullInfo info = new PatientFullInfo(patient);

        assertThat(info.getId()).isEqualTo(patient.getIdStr());
        assertThat(info.getDni()).isEqualTo(27890987);
        assertThat(info.getFirstName()).isEqualTo("Richard");
        assertThat(info.getLastName()).isEqualTo("Kent");
        assertThat(info.getGender()).isEqualTo("M");
        assertThat(info.getSocialSecurityOrg()).isEqualTo("Swiss Medical");
        assertThat(info.getSocialId()).isEqualTo("123456");
        assertThat(info.getBirthday()).isEqualTo("1980-05-04T00:00:00Z");
        assertThat(info.getFirstVisit()).isEqualTo("2016-11-09T10:15:30Z");
        assertThat(info.getPhone()).isEqualTo("555-1234");
        assertThat(info.getComments()).isEqualTo("Allergic to penicillin");
        assertThat(info.getCity()).isEqualTo("Brighton");
        assertThat(info.getStreet()).isEqualTo("Stroudley");
        assertThat(info.getStreetNum()).isEqualTo("150");
        assertThat(info.getApartment()).isEqualTo("5D");
    }

    @Test
    public void leavesDatesNullWhenPatientHasNone() {
        Patient patient = new Patient(accountService, practiceService);

        PatientFullInfo info = new PatientFullInfo(patient);

        assertThat(info.getBirthday()).isNull();
        assertThat(info.getFirstVisit()).isNull();
    }

    @Test
    public void convertsBackToPatient() {
        PatientFullInfo info = new PatientFullInfo(buildPatient());

        Optional<Patient> converted = info.getPatient(accountService, practiceService);

        assertThat(converted).isPresent();
        Patient patient = converted.get();
        assertThat(patient.getId()).isEqualTo(info.getId());
        assertThat(patient.getDni()).isEqualTo(27890987);
        assertThat(patient.getFirstName()).isEqualTo("Richard");
        assertThat(patient.getLastName()).isEqualTo("Kent");
        assertThat(patient.getGender()).isEqualTo("M");
        assertThat(patient.getSocialSecurityOrg()).isEqualTo("Swiss Medical");
        assertThat(patient.getSocialId()).isEqualTo("123456");
        assertThat(patient.getBirthday()).isEqualTo(Instant.parse("1980-05-04T00:00:00Z"));
        assertThat(patient.getFirstVisit()).isEqualTo(Instant.parse("2016-11-09T10:15:30Z"));
        assertThat(patient.getPhone()).isEqualTo("555-1234");
        assertThat(patient.getComments()).isEqualTo("Allergic to penicillin");
        assertThat(patient.getAddress()).isPresent();
        Address address = patient.getAddress().get();
        assertThat(address.getCity()).isEqualTo("Brighton");
        assertThat(address.getStreet()).isEqualTo("Stroudley");
        assertThat(address.getNumber()).isEqualTo("150");
        assertThat(address.getApartment()).isEqualTo("5D");
    }

    @Test
    public void convertsToPatientWithGeneratedIdWhenIdIsMissing() {
        PatientFullInfo info = new PatientFullInfo();
        info.setFirstName("Jane");
        info.setLastName("Doe");

        Patient patient = info.getPatient(accountService, practiceService).orElseThrow();

        assertThat(patient.getId()).isNotBlank();
        assertThat(patient.getBirthday()).isNull();
        assertThat(patient.getFirstVisit()).isNull();
    }

    @Test
    public void settersFeedGetters() {
        PatientFullInfo info = new PatientFullInfo();
        info.setId("507f1f77bcf86cd799439011");
        info.setDni(11223344);
        info.setFirstName("Ana");
        info.setLastName("Lopez");
        info.setCity("Rosario");
        info.setStreet("Cordoba");
        info.setStreetNum("1200");
        info.setApartment("2A");
        info.setSocialSecurityOrg("OSDE");
        info.setSocialId("AB-9");
        info.setBirthday("1990-01-01T00:00:00Z");
        info.setGender("F");
        info.setPhone("555-9876");
        info.setComments("None");
        info.setFirstVisit("2020-02-02T00:00:00Z");

        assertThat(info.getId()).isEqualTo("507f1f77bcf86cd799439011");
        assertThat(info.getDni()).isEqualTo(11223344);
        assertThat(info.getFirstName()).isEqualTo("Ana");
        assertThat(info.getLastName()).isEqualTo("Lopez");
        assertThat(info.getCity()).isEqualTo("Rosario");
        assertThat(info.getStreet()).isEqualTo("Cordoba");
        assertThat(info.getStreetNum()).isEqualTo("1200");
        assertThat(info.getApartment()).isEqualTo("2A");
        assertThat(info.getSocialSecurityOrg()).isEqualTo("OSDE");
        assertThat(info.getSocialId()).isEqualTo("AB-9");
        assertThat(info.getBirthday()).isEqualTo("1990-01-01T00:00:00Z");
        assertThat(info.getGender()).isEqualTo("F");
        assertThat(info.getPhone()).isEqualTo("555-9876");
        assertThat(info.getComments()).isEqualTo("None");
        assertThat(info.getFirstVisit()).isEqualTo("2020-02-02T00:00:00Z");
        assertThat(info.toString()).contains("Ana", "Lopez", "Rosario");
    }
}
