package example;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class LabelPool {
    private final Map<String, Queue<String>> labels = new HashMap<>();
    private int realCalls;

    public void add(String area, String label) {
        labels.computeIfAbsent(area, key -> new ArrayDeque<>()).add(label);
    }

    public String take(String area) {
        realCalls++;
        Queue<String> queue = labels.get(area);
        if (queue == null || queue.isEmpty()) {
            throw new IllegalStateException("ラベル切れ: " + area);
        }
        return queue.remove();
    }

    public int remaining(String area) {
        Queue<String> queue = labels.get(area);
        return queue == null ? 0 : queue.size();
    }

    public int realCalls() {
        return realCalls;
    }
}
