import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SharedListTest {
    @Test
    void addingToTheInputAlsoChangesTheRecord() {
        List<String> original = new ArrayList<>(List.of("要確認"));
        TaskView view = new TaskView(original);
        original.add("至急");
        assertEquals(List.of("要確認", "至急"), view.labels());
    }

    @Test
    void clearingTheAccessorAlsoEmptiesTheInput() {
        List<String> original = new ArrayList<>(List.of("要確認"));
        TaskView view = new TaskView(original);
        view.labels().clear();
        assertTrue(original.isEmpty());
    }
}
