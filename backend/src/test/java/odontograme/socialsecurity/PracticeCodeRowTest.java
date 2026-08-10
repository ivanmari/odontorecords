package odontograme.socialsecurity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class PracticeCodeRowTest {

    @Test
    public void holdsTariffDataForASocialSecurityCode() {
        PracticeCodeRow row = new PracticeCodeRow();

        row.setCode("02.01");
        row.setDescription("Filling");
        row.setPaidBySocialSec(100);
        row.setPaidByPatient(20);
        row.setColored(true);

        assertThat(row.getCode()).isEqualTo("02.01");
        assertThat(row.getDescription()).isEqualTo("Filling");
        assertThat(row.getPaidBySocialSec()).isEqualTo(100);
        assertThat(row.getPaidByPatient()).isEqualTo(20);
        assertThat(row.isColored()).isTrue();
    }

    @Test
    public void tableKeepsEntriesAndProviderIdentity() {
        PracticeCodeTable table = new PracticeCodeTable();
        PracticeCodeRow row = new PracticeCodeRow();
        row.setCode("01.01");
        row.setColored(false);

        table.addEntry(row);
        table.setHealthProviderName("Swiss Medical");
        table.updateEntry(row);

        assertThat(table.getEntries()).containsExactly(row);
        assertThat(table.getHealthProviderName()).isEqualTo("Swiss Medical");
        assertThat(table.getId()).isZero();

        table.removeEntry(row);
        assertThat(table.getEntries()).isEmpty();
        assertThat(table.isFillingPractice("01.01")).isFalse();
    }
}
