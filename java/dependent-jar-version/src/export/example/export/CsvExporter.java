package example.export;

import java.util.List;

public final class CsvExporter {
    private CsvExporter() {}

    public static String export(List<String> orderIds) {
        return "order_id\n" + String.join("\n", orderIds);
    }
}
