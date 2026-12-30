package example;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static example.UnitPrice.*;
import static org.junit.jupiter.api.Assertions.*;

class UnitPriceTest {
    @Test
    void doubleIsAlreadyBelowTheBoundaryBeforeRounding() {
        BigDecimal actual = viaDouble("1.005");
        assertEquals("1.00499999999999989341858963598497211933135986328125",
                actual.toPlainString());
        assertTrue(actual.compareTo(fromText("1.005")) < 0);
        assertEquals("1.00", toCents(actual).toPlainString());
        assertEquals("1.01", toCents(fromText("1.005")).toPlainString());
        assertEquals("1.01", toCents(fromLegacyDouble(1.005)).toPlainString());
    }

    @Test
    void roundTheOriginalDecimalOnBothSidesOfTheBoundary() {
        assertEquals("1.00", toCents(fromText("1.004")).toPlainString());
        assertEquals("1.01", toCents(fromText("1.005")).toPlainString());
        assertEquals("1.01", toCents(fromText("1.006")).toPlainString());
        assertEquals("-1.01", toCents(fromText("-1.005")).toPlainString());
    }

    @Test
    void originalTextCanBeLostBeforeValueOf() {
        String lower = "1.00499999999999999";
        String middle = "1.005";
        double a = Double.parseDouble(lower);
        double b = Double.parseDouble(middle);
        assertEquals(a, b);
        assertEquals("1.00", toCents(fromText(lower)).toPlainString());
        assertEquals("1.01", toCents(fromText(middle)).toPlainString());
        assertEquals("1.01", toCents(fromLegacyDouble(a)).toPlainString());
        assertEquals(fromLegacyDouble(a), fromLegacyDouble(b));
    }

    @Test
    void valueOfCannotUndoFloatingPointAddition() {
        BigDecimal late = fromLegacyDouble(0.1 + 0.2);
        BigDecimal early = fromText("0.1").add(fromText("0.2"));
        assertEquals("0.30000000000000004", late.toPlainString());
        assertEquals("0.3", early.toPlainString());
        assertTrue(late.compareTo(early) > 0);
    }

    @Test
    void trailingZerosArePartOfTextInput() {
        assertEquals("1.20", fromText("1.20").toPlainString());
        assertEquals("1.2", fromLegacyDouble(1.20).toPlainString());
        assertEquals(0, fromText("1.20").compareTo(fromLegacyDouble(1.20)));
    }
}
