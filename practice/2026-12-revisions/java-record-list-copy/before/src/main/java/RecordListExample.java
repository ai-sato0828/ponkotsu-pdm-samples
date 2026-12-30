import java.util.ArrayList;
import java.util.List;

record TaskView(List<String> labels) {}

class RecordListExample {
    public static void main(String[] args) {
        List<String> original = new ArrayList<>(List.of("要確認"));
        TaskView view = new TaskView(original);
        original.add("至急");
        System.out.println(view.labels()); // [要確認, 至急]
    }
}
