package example;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArrayFloatingEqualityTest {
    @Test
    void missingValuesMatchInArraysAndJUnitButNotWithPrimitiveOperator() {
        double[] previous = {Double.NaN};
        double[] current = {Double.NaN};

        assertFalse(previous[0] == current[0]);
        assertTrue(Arrays.equals(previous, current));
        assertArrayEquals(previous, current);
        assertArrayEquals(previous, current, 0.0);
    }

    @Test
    void signedZerosMatchWithPrimitiveOperatorOrJUnitDeltaButNotWithExactArrayComparison() {
        double[] previous = {0.0};
        double[] current = {-0.0};

        assertTrue(previous[0] == current[0]);
        assertFalse(Arrays.equals(previous, current));
        assertThrows(AssertionFailedError.class, () -> assertArrayEquals(previous, current));
        assertArrayEquals(previous, current, 0.0);
    }

    @Test
    void finiteReadingsMatchOnlyWhenTheirDifferenceFitsTheChosenDelta() {
        double[] previous = {0.0};
        double[] current = {0.0004};

        assertFalse(previous[0] == current[0]);
        assertFalse(Arrays.equals(previous, current));
        assertThrows(AssertionFailedError.class, () -> assertArrayEquals(previous, current));
        assertThrows(AssertionFailedError.class, () -> assertArrayEquals(previous, current, 0.0001));
        assertArrayEquals(previous, current, 0.001);
    }

    @Test
    void aRealZeroIsNotAMissingValueEvenWithALargeDelta() {
        double[] previous = {Double.NaN};
        double[] current = {0.0};

        assertFalse(previous[0] == current[0]);
        assertFalse(Arrays.equals(previous, current));
        assertThrows(AssertionFailedError.class, () -> assertArrayEquals(previous, current));
        assertThrows(AssertionFailedError.class, () -> assertArrayEquals(previous, current, 1000.0));
    }
}
