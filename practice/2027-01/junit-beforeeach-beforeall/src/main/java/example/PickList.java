package example;

import java.util.ArrayList;
import java.util.List;

public final class PickList {
    private final List<String> pending;

    public PickList(List<String> labels) {
        pending = new ArrayList<>(labels);
    }

    public boolean pick(String label) {
        return pending.remove(label);
    }

    public List<String> remaining() {
        return List.copyOf(pending);
    }
}
