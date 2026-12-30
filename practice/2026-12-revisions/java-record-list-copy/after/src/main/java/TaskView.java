import java.util.List;

public record TaskView(List<String> labels) {
    public TaskView {
        labels = List.copyOf(labels);
    }
}
