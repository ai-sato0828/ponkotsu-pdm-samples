package example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CorrectionPeriodTest {
    private final CorrectionPeriod period = new CorrectionPeriod();

    @ParameterizedTest
    @CsvSource({
            "-1, false, false",
            " 0, true,  true",
            "30, true,  true",
            "31, false, true",
            "44, false, true",
            "45, false, true",
            "46, false, false"
    })
    void newApplications(int days, boolean oldResult, boolean newResult) {
        LocalDate applied = LocalDate.of(2027, 4, 1);
        LocalDate corrected = applied.plusDays(days);
        assertEquals(oldResult, period.before(applied, corrected));
        assertEquals(newResult, period.canCorrect(applied, corrected));
    }

    @Test
    void previousApplicationsKeepTheirOriginalLimit() {
        LocalDate applied = LocalDate.of(2027, 3, 31);
        LocalDate april30 = LocalDate.of(2027, 4, 30);
        LocalDate may1 = LocalDate.of(2027, 5, 1);
        assertTrue(period.canCorrect(applied, april30));
        assertFalse(period.before(applied, may1));
        assertTrue(period.replacedNumberOnly(applied, may1));
        assertFalse(period.canCorrect(applied, may1));
    }

    @Test
    void firstDayUnderTheNewRuleHasAnInclusiveDeadline() {
        LocalDate applied = LocalDate.of(2027, 4, 1);
        assertTrue(period.canCorrect(applied, LocalDate.of(2027, 5, 16)));
        assertFalse(period.canCorrect(applied, LocalDate.of(2027, 5, 17)));
    }
}
