package example;

import java.util.List;
import org.junit.jupiter.api.Test;

import static example.ShipmentReadiness.Result.*;
import static org.junit.jupiter.api.Assertions.*;

class ShipmentReadinessTest {
    private final ShipmentReadiness readiness = new ShipmentReadiness();

    @Test
    void oldImplementationAcceptsEmptyList() {
        assertTrue(readiness.canShipBefore(List.of()));
    }

    @Test
    void allMatchDoesNotCallPredicateForEmptyInput() {
        assertTrue(List.<ShipmentReadiness.Line>of().stream()
                .allMatch(line -> fail("empty input never reaches allocation check")));
    }

    @Test
    void emptyListIsRejectedForItsOwnReason() {
        assertEquals(NO_LINES, readiness.check(List.of()));
    }

    @Test
    void aSingleUnallocatedLineBlocksShipping() {
        var allocated = new ShipmentReadiness.Line("A01", true);
        var unallocated = new ShipmentReadiness.Line("B02", false);
        assertEquals(UNALLOCATED, readiness.check(List.of(allocated, unallocated)));
    }

    @Test
    void twoAllocatedLinesAreReady() {
        var first = new ShipmentReadiness.Line("A01", true);
        var second = new ShipmentReadiness.Line("B02", true);
        assertEquals(READY, readiness.check(List.of(first, second)));
    }
}
