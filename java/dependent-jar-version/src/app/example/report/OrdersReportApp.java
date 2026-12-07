package example.report;

import example.export.CsvExporter;
import java.util.List;

public final class OrdersReportApp {
    public static void main(String[] args) {
        List<String> orderIds = List.of("A101", "A102", "A103");
        if (args.length == 1 && "--export".equals(args[0])) {
            System.out.println(CsvExporter.export(orderIds));
            return;
        }
        System.out.println("orders=" + orderIds.size());
    }
}
