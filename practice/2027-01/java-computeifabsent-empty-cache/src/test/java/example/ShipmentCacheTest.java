package example;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ShipmentCacheTest {
    private final List<String> queries = new ArrayList<>();
    private final List<String> east = new ArrayList<>();
    private final ShipmentCache cache = new ShipmentCache(store -> {
        queries.add(store);
        return store.equals("E") ? east : List.of("W-8");
    });

    @Test
    void nullDoesNotRecordAnEmptyResult() {
        assertEquals(List.of(), cache.findWithoutEmptyCache("E"));
        assertFalse(cache.isCached("E"));
        assertEquals(List.of(), cache.findWithoutEmptyCache("E"));
        assertEquals(List.of("E", "E"), queries);
    }

    @Test
    void emptyAndNonEmptyResultsAreCachedPerStore() {
        assertFalse(cache.isCached("E"));
        assertEquals(List.of(), cache.find("E"));
        assertTrue(cache.isCached("E"));
        assertEquals(List.of("W-8"), cache.find("W"));
        assertEquals(List.of(), cache.find("E"));
        assertEquals(List.of("W-8"), cache.find("W"));
        assertEquals(List.of("E", "W"), queries);
    }

    @Test
    void anInsertRequiresInvalidatingTheEmptyResult() {
        assertEquals(List.of(), cache.find("E"));
        east.add("E-9");
        assertEquals(List.of(), cache.find("E"));
        assertEquals(List.of("E"), queries);
        cache.invalidate("E");
        assertFalse(cache.isCached("E"));
        assertEquals(List.of("E-9"), cache.find("E"));
        assertEquals(List.of("E", "E"), queries);
    }

    @Test
    void failedSearchDoesNotMeanZeroShipments() {
        ShipmentCache flaky = new ShipmentCache(key -> {
            queries.add(key);
            if (queries.size() == 1) {
                throw new IllegalStateException("search failed");
            }
            return List.of("E-9");
        });
        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> flaky.find("E"));
        assertEquals("search failed", failure.getMessage());
        assertFalse(flaky.isCached("E"));
        assertEquals(List.of("E-9"), flaky.find("E"));
        assertEquals(List.of("E", "E"), queries);
    }

    @Test
    void aStoredNullAlsoTriggersTheFunction() {
        Map<String, List<String>> map = new HashMap<>();
        map.put("E", null);
        assertNull(map.computeIfAbsent("E", key -> {
            queries.add(key);
            return null;
        }));
        assertTrue(map.containsKey("E"));
        assertNull(map.get("E"));
        assertEquals(List.of(), map.computeIfAbsent("E", key -> {
            queries.add(key);
            return List.of();
        }));
        assertEquals(List.of("E", "E"), queries);
        assertEquals(List.of(), map.get("E"));
    }
}
