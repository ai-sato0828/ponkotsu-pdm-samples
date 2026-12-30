import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CopiedListTest {
    @Test
    void addingToTheInputKeepsTheOriginalSnapshot() {
        List<String> original = new ArrayList<>(List.of("要確認"));
        TaskView view = new TaskView(original);
        original.add("至急");
        assertEquals(List.of("要確認", "至急"), original);
        assertEquals(List.of("要確認"), view.labels());
    }

    @Test
    void changingTheReturnedListIsRejected() {
        TaskView view = new TaskView(new ArrayList<>(List.of("要確認")));
        assertThrows(UnsupportedOperationException.class, () -> view.labels().add("至急"));
        assertEquals(List.of("要確認"), view.labels());
    }

    @Test
    void noLabelsIsAValidEmptyList() {
        assertTrue(new TaskView(List.of()).labels().isEmpty());
    }

    @Test
    void absentListFailsAtConstruction() {
        assertThrows(NullPointerException.class, () -> new TaskView(null));
    }

    @Test
    void nullElementFailsAtConstruction() {
        // List.ofでは先に例外が出るため、nullを入れられる入力で試す。
        List<String> input = Arrays.asList("要確認", null);
        assertThrows(NullPointerException.class, () -> new TaskView(input));
    }

    @Test
    void copyingAListDoesNotCopyMutableElements() {
        record Batch(List<StringBuilder> labels) {
            Batch { labels = List.copyOf(labels); }
        }
        StringBuilder first = new StringBuilder("要確認");
        var original = new ArrayList<>(List.of(first));
        Batch batch = new Batch(original);
        original.clear();
        first.append("・至急");
        assertEquals(1, batch.labels().size());
        assertEquals("要確認・至急", batch.labels().get(0).toString());
    }

    @Test
    void taskResponseUsesComponentValues() {
        TaskResponse response = new TaskResponse(17L, "見積確認", false);
        assertEquals(17L, response.id());
        assertEquals("見積確認", response.title());
        assertFalse(response.completed());
        assertEquals(response, new TaskResponse(17L, "見積確認", false));
        assertNotEquals(response, new TaskResponse(17L, "見積確認", true));
    }
}
