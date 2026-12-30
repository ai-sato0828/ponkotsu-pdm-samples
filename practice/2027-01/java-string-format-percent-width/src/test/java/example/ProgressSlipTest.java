package example;

import org.junit.jupiter.api.Test;

import java.util.IllegalFormatConversionException;
import java.util.Locale;
import java.util.MissingFormatArgumentException;
import java.util.UnknownFormatConversionException;

import static org.junit.jupiter.api.Assertions.*;

class ProgressSlipTest {
    @Test
    void missingSecondArgument() {
        MissingFormatArgumentException error = assertThrows(MissingFormatArgumentException.class,
                () -> ProgressSlip.missingRate(7));
        assertEquals("%d", error.getFormatSpecifier());
    }

    @Test
    void digitsInAStringAreNotAnInteger() {
        IllegalFormatConversionException error = assertThrows(IllegalFormatConversionException.class,
                () -> ProgressSlip.textRate(7, "75"));
        assertEquals('d', error.getConversion());
        assertEquals(String.class, error.getArgumentClass());
    }

    @Test
    void lonePercentAtEndIsInvalid() {
        UnknownFormatConversionException error = assertThrows(UnknownFormatConversionException.class,
                () -> ProgressSlip.singlePercent(7, 75));
        assertEquals("%", error.getConversion());
        assertEquals("作業 0007 進捗 75%", ProgressSlip.print(7, 75));
    }

    @Test
    void widthDoesNotLimitTheMaximumNumberOfDigits() {
        assertEquals("0007", String.format(Locale.ROOT, "%04d", 7));
        assertEquals("10000", String.format(Locale.ROOT, "%04d", 10000));
        assertEquals("-001", String.format(Locale.ROOT, "%04d", -1));
    }

    @Test
    void edgeValuesFitTheSlip() {
        assertEquals("作業 0001 進捗 0%", ProgressSlip.print(1, 0));
        assertEquals("作業 9999 進捗 100%", ProgressSlip.print(9999, 100));
    }

    @Test
    void disallowMissingAndOverflowingNumbers() {
        for (int number : new int[]{0, 10000}) {
            IllegalArgumentException error = assertThrowsExactly(IllegalArgumentException.class,
                    () -> ProgressSlip.print(number, 75));
            assertEquals("作業番号は1から9999までです", error.getMessage());
        }
    }

    @Test
    void rejectOutOfRangePercentages() {
        for (int rate : new int[]{-1, 101}) {
            IllegalArgumentException error = assertThrowsExactly(IllegalArgumentException.class,
                    () -> ProgressSlip.print(7, rate));
            assertEquals("進捗率は0から100までです", error.getMessage());
        }
    }
}
