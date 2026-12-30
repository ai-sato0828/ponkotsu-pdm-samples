package example;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static example.DeskReport.*;
import static example.DeskReport.Desk.*;
import static org.junit.jupiter.api.Assertions.*;

class DeskReportTest {
    private final List<Ticket> tickets = List.of(
            new Ticket(EAST, true), new Ticket(EAST, true), new Ticket(WEST, false));

    @Test
    void defaultForLookupDoesNotCreateAKey() {
        Map<Desk, Long> counts = openOnly(tickets);
        assertEquals(Map.of(EAST, 2L), counts);
        assertEquals(0L, counts.getOrDefault(WEST, 0L));
        assertFalse(counts.containsKey(WEST));
    }

    @Test
    void filteringRetainsOnlyDesksPresentInTheSource() {
        Map<Desk, Long> counts = seenDesks(tickets);
        assertEquals(Map.of(EAST, 2L, WEST, 0L), counts);
        assertFalse(counts.containsKey(NORTH));
    }

    @Test
    void reportIncludesBothKindsOfZero() {
        Map<Desk, Long> report = allDesks(tickets);
        assertEquals(Map.of(EAST, 2L, WEST, 0L, NORTH, 0L), report);
        assertEquals(List.of(EAST, WEST, NORTH), List.copyOf(report.keySet()));
        assertEquals(2L, report.values().stream().mapToLong(Long::longValue).sum());
    }

    @Test
    void emptyInputStillHasThreeReportRows() {
        assertTrue(openOnly(List.of()).isEmpty());
        assertTrue(seenDesks(List.of()).isEmpty());
        assertEquals(Map.of(EAST, 0L, WEST, 0L, NORTH, 0L), allDesks(List.of()));
    }

    @Test
    void sourceOrderDoesNotChangeDisplayOrder() {
        List<Ticket> reversed = List.of(new Ticket(NORTH, true), new Ticket(EAST, false));
        Map<Desk, Long> report = allDesks(reversed);
        assertEquals(Map.of(EAST, 0L, WEST, 0L, NORTH, 1L), report);
        assertEquals(List.of(EAST, WEST, NORTH), List.copyOf(report.keySet()));
    }

    @Test
    void missingDeskIsAnInputError() {
        NullPointerException error = assertThrows(NullPointerException.class,
                () -> new Ticket(null, true));
        assertEquals("受付窓口が未設定です", error.getMessage());
    }
}
