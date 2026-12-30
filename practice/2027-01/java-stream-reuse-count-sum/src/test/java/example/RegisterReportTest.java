package example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static example.RegisterReport.*;
import static org.junit.jupiter.api.Assertions.*;

class RegisterReportTest {
    private final Entry sale = new Entry(1200, false);
    private final Entry cancelled = new Entry(9000, true);
    private final Entry refund = new Entry(-200, false);
    private final List<Entry> entries = List.of(sale, cancelled, refund);

    @Test
    void countStopsReuseEvenOnEmptyInput() {
        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> reuse(entries));
        assertEquals("stream has already been operated upon or closed", error.getMessage());
        assertThrows(IllegalStateException.class, () -> reuse(List.of()));
    }

    @Test
    void bothSummariesIncludeRefundsAndSkipCancelledEntries() {
        Totals expected = new Totals(2, 1000);
        assertEquals(expected, summarize(entries));
        assertEquals(expected, twoPasses(entries));
        assertEquals(3, entries.size());
    }

    @Test
    void zeroSumDoesNotTellUsTheCount() {
        assertEquals(new Totals(0, 0), summarize(List.of()));
        assertEquals(new Totals(0, 0), summarize(List.of(cancelled)));
        assertEquals(new Totals(2, 0), summarize(List.of(sale, new Entry(-1200, false))));
    }

    @Test
    void displayedRowsAndTotalsReferToTheSameEntries() {
        Detail detail = withRows(entries);
        assertEquals(List.of(sale, refund), detail.rows());
        assertEquals(new Totals(2, 1000), detail.totals());
        assertEquals(detail.rows().size(), detail.totals().count());
    }

    @Test
    void sumCanExceedTheIntRange() {
        List<Entry> large = List.of(new Entry(Integer.MAX_VALUE, false), new Entry(1, false));
        Totals expected = new Totals(2, 2147483648L);
        assertEquals(expected, summarize(large));
        assertEquals(expected, twoPasses(large));
        assertEquals(expected, withRows(large).totals());
    }
}
