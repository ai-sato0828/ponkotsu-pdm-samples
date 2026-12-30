package lesson;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MapOperationsTest {
    record Order(String status) {}
    record User(String id, String name) {}
    static class DuplicateUserException extends RuntimeException {
        DuplicateUserException(String id) { super(id); }
    }

    @Test
    void repeatedPut() {
        Map<String, Integer> map = new HashMap<>();

        System.out.println(map.put("A", 1));
        System.out.println(map.put("A", 2));
        assertEquals(2, map.get("A"));
    }

    @Test
    void previousAndCurrent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("A", 1);

        Integer previous = map.put("A", 2);
        Integer current = map.get("A");

        System.out.println(previous); // 1
        System.out.println(current);  // 2
        assertEquals(1, previous);
        assertEquals(2, current);
    }

    @Test
    void twoNulls() {
        Map<String, Integer> map = new HashMap<>();
        map.put("A", null);

        System.out.println(map.put("A", 10)); // null
        System.out.println(map.put("B", 10)); // null
        assertEquals(Map.of("A", 10, "B", 10), map);
    }

    @Test
    void primitiveReturn() {
        Map<String, Integer> map = new HashMap<>();
        for (int retry = 1; retry <= 2; retry++) {
            try {
                int previous = map.put("X", 1);
                System.out.println(retry + "回目の戻り値=" + previous);
            } catch (NullPointerException ex) {
                System.out.println(retry + "回目は例外、現在値=" + map.get("X"));
            }
        }
        assertEquals(1, map.get("X"));
        Map<String, Integer> first = new HashMap<>();
        assertThrows(NullPointerException.class, () -> {
            int previous = first.put("X", 1);
        });
        assertEquals(1, first.get("X"));
        int again = first.put("X", 1);
        assertEquals(1, again);
        first.put("X", null);
        assertThrows(NullPointerException.class, () -> {
            int previous = first.put("X", 1);
        });
        assertEquals(1, first.get("X"));
    }

    @Test
    void boxedReturn() {
        Map<String, Integer> map = new HashMap<>();
        for (int retry = 1; retry <= 2; retry++) {
            Integer previous = map.put("X", 1);
            System.out.println(retry + "回目の戻り値=" + previous);
            if (retry == 1) assertNull(previous);
            else assertEquals(1, previous);
        }
    }

    static void register(Map<String, User> users, User user) {
        User existing = users.putIfAbsent(user.id(), user);
        if (existing != null) {
            throw new DuplicateUserException(user.id());
        }
    }

    @Test
    void duplicateKeepsTheFirstUser() {
        Map<String, User> users = new HashMap<>();
        User first = new User("U001", "先の行");
        register(users, first);
        assertThrows(DuplicateUserException.class,
                () -> register(users, new User("U001", "後の行")));
        assertSame(first, users.get("U001"));
    }

    @Test
    void nullResultAndPresence() {
        Map<String, Integer> a = new HashMap<>();
        assertNull(a.putIfAbsent("A", null));
        assertTrue(a.containsKey("A"));
        Map<String, Integer> b = new HashMap<>();
        assertNull(b.computeIfAbsent("A", k -> null));
        assertFalse(b.containsKey("A"));
        Map<String, Integer> c = new HashMap<>();
        c.put("A", null);
        assertNull(c.computeIfAbsent("A", k -> null));
        assertTrue(c.containsKey("A"));
    }

    @Test
    void replaceExistingOnly() {
        Map<String, Integer> scores = new HashMap<>();
        scores.put("U001", null);

        boolean registered = scores.containsKey("U001");
        Integer previous = scores.replace("U001", 90);
        System.out.println(registered);          // true
        System.out.println(previous);            // null
        System.out.println(scores.get("U001"));  // 90

        System.out.println(scores.containsKey("U002")); // false
        System.out.println(scores.replace("U002", 90)); // null
        System.out.println(scores.containsKey("U002")); // false
        assertTrue(registered);
        assertNull(previous);
        assertEquals(90, scores.get("U001"));
        assertFalse(scores.containsKey("U002"));
        assertFalse(scores.replace("U001", 88, 95));
        assertTrue(scores.replace("U001", 90, 95));
    }

    @Test
    void countByStatus() {
        List<Order> orders = List.of(new Order("NEW"), new Order("SENT"), new Order("NEW"));
        Map<String, Integer> counts = new HashMap<>();

        for (Order order : orders) {
            counts.merge(order.status(), 1, Integer::sum);
        }
        assertEquals(Map.of("NEW", 2, "SENT", 1), counts);
        counts.put("NEW", null);
        assertEquals(1, counts.merge("NEW", 1, Integer::sum));
    }

    @Test
    void mergeRejectsNullInput() {
        Map<String, Integer> counts = new HashMap<>();
        assertThrows(NullPointerException.class, () -> counts.merge("NEW", null, Integer::sum));
    }

    @Test
    void immutableMapRejectsPut() {
        Map<String, Integer> fixed = Map.of("A", 1);
        assertThrows(UnsupportedOperationException.class, () -> fixed.put("A", 2));
        assertEquals(1, fixed.get("A"));
    }
}
