package example;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Locale;

import static example.DeliveryDate.*;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryDateTest {
    @Test
    void checkWeekRulesUsedForThisExample() {
        WeekFields jp = WeekFields.of(Locale.JAPAN);
        WeekFields uk = WeekFields.of(Locale.UK);
        assertEquals(DayOfWeek.SUNDAY, jp.getFirstDayOfWeek());
        assertEquals(1, jp.getMinimalDaysInFirstWeek());
        assertEquals(DayOfWeek.MONDAY, uk.getFirstDayOfWeek());
        assertEquals(4, uk.getMinimalDaysInFirstWeek());
    }

    @Test
    void japanSwitchesOnTheSundayBeforeJanuaryFirst() {
        LocalDate saturday = LocalDate.of(2026, 12, 26);
        LocalDate sunday = saturday.plusDays(1);
        assertEquals("2026-12-26", mixed(saturday, Locale.JAPAN));
        assertEquals("2027-12-27", mixed(sunday, Locale.JAPAN));
        assertEquals("2026-12-27", mixed(sunday, Locale.UK));
        assertEquals("2026-12-27", yearOfEra(sunday, Locale.JAPAN));
        assertEquals("2026-12-27", calendar(sunday));
        assertEquals("delivery-2026-12-27.csv", dailyFile(sunday));
    }

    @Test
    void newYearInTheUkCanRepeatLastYearsLabel() {
        LocalDate first = LocalDate.of(2026, 1, 1);
        LocalDate next = LocalDate.of(2027, 1, 1);
        assertEquals("2026-01-01", mixed(first, Locale.UK));
        assertEquals("2026-01-01", mixed(next, Locale.UK));
        assertEquals("2027-01-01", mixed(next, Locale.JAPAN));
        assertNotEquals(dailyFile(first), dailyFile(next));
        assertEquals("delivery-2027-01-01.csv", dailyFile(next));
        assertEquals("2026-W53-5", isoWeekDate(next));
        assertEquals("2027-W01-1", isoWeekDate(next.plusDays(3)));
    }

    @Test
    void yearZeroSeparatesYearOfEraFromProlepticYear() {
        LocalDate date = LocalDate.of(0, 1, 1);
        assertEquals("0001-01-01", yearOfEra(date, Locale.ROOT));
        assertEquals("0000-01-01", calendar(date));
    }

    @Test
    void dailyLabelsRoundTripAcrossBothBoundaries() {
        LocalDate start = LocalDate.of(2026, 12, 26);
        for (int i = 0; i < 10; i++) {
            LocalDate date = start.plusDays(i);
            assertEquals(date, LocalDate.parse(calendar(date)));
            assertEquals("delivery-" + calendar(date) + ".csv", dailyFile(date));
        }
    }
}
