import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

class CompactDateTest {
    @Test
    void endOfFebruary() {
        assertEquals(LocalDate.of(2026, 2, 28), CompactDate.parse("20260228"));
    }

    @Test
    void leapDay() {
        assertEquals(LocalDate.of(2024, 2, 29), CompactDate.parse("20240229"));
    }

    @Test
    void invalidCalendarDay() {
        assertThrows(DateTimeParseException.class, () -> CompactDate.parse("20260230"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"2026-02-28", "２０２６０２２８", "2026028"})
    void badShape(String input) {
        assertThrows(IllegalArgumentException.class, () -> CompactDate.parse(input));
    }

    @Test
    void smartChangesTheDate() {
        var formatter = DateTimeFormatter.ofPattern("uuuuMMdd", Locale.ROOT);
        assertEquals(LocalDate.of(2026, 2, 28), LocalDate.parse("20260230", formatter));
    }
}
