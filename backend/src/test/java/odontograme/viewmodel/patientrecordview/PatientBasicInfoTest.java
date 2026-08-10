package odontograme.viewmodel.patientrecordview;

import odontograme.bookkeeping.AccountServiceMock;
import odontograme.patientrecords.Patient;
import odontograme.patientrecords.odontogram.PracticeServicesMock;
import odontograme.patientrecords.personaldata.Address;
import odontograme.service.AccountService;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PatientBasicInfoTest {

    @Test
    public void summarizesPatientIdentityAddressAndBalance() {
        AccountService accountService = new AccountServiceMock() {
            @Override
            public int getBalance(String patientId) {
                return -350;
            }
        };
        Patient patient = new Patient(accountService, new PracticeServicesMock());
        patient.setFirstName("Richard");
        patient.setLastName("Kent");
        patient.setSocialSecurityOrg("Swiss Medical");
        patient.setAddress(new Address("Brighton", "Stroudley", "150", "5D"));

        PatientBasicInfo info = new PatientBasicInfo(patient);

        assertThat(info.getId()).isEqualTo(patient.getIdStr());
        assertThat(info.getFullName()).isEqualTo("Richard Kent");
        assertThat(info.getSocialSec()).isEqualTo("Swiss Medical");
        assertThat(info.getAddress()).isEqualTo("Stroudley 150, Brighton");
        assertThat(info.getBalance()).isEqualTo(-350);
    }

    @Test
    public void rendersEmptyAddressWhenPatientHasNoAddressData() {
        Patient patient = new Patient(new AccountServiceMock(), new PracticeServicesMock());
        patient.setFirstName("Jane");
        patient.setLastName("Doe");

        PatientBasicInfo info = new PatientBasicInfo(patient);

        assertThat(info.getAddress()).isEqualTo(" , ");
        assertThat(info.getBalance()).isZero();
    }
}
