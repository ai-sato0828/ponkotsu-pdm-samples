import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

public final class MultilineCsvSample {
    private static final String SAMPLE =
            "order_id,memo,quantity\r\n"
            + "A101,\"確認,済み\r\n翌朝出荷\",2\r\n"
            + "A102,通常,1\r\n";

    private static final CSVFormat FORMAT = CSVFormat.RFC4180.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setDuplicateHeaderMode(DuplicateHeaderMode.DISALLOW)
            .get();

    record Order(String id, String memo, int quantity) {}

    static List<Order> readOrders(String text) throws IOException {
        List<Order> orders = new ArrayList<>();
        try (var parser = FORMAT.parse(new StringReader(text))) {
            for (CSVRecord record : parser.getRecords()) {
                if (!record.isConsistent()) {
                    throw new IllegalArgumentException("列数がヘッダーと不一致");
                }
                orders.add(new Order(
                        record.get("order_id"),
                        record.get("memo"),
                        Integer.parseInt(record.get("quantity"))));
            }
        }
        return orders;
    }

    public static void main(String[] args) throws IOException {
        List<String> physicalLines = SAMPLE.lines().toList();
        List<Order> orders = readOrders(SAMPLE);
        int splitColumns = physicalLines.get(1).split(",", -1).length;

        equal(3L, physicalLines.stream().skip(1).count());
        equal(3, splitColumns);
        equal(2, orders.size());
        equal(List.of(
                new Order("A101", "確認,済み\r\n翌朝出荷", 2),
                new Order("A102", "通常", 1)), orders);
        equal("記号\"を含む", readOrders(
                "order_id,memo,quantity\r\nA103,\"記号\"\"を含む\",1\r\n").get(0).memo());

        try {
            readOrders("order_id,memo,quantity\r\nA104,備考\r\n");
            throw new AssertionError("列不足が受理された");
        } catch (IllegalArgumentException e) {
            equal("列数がヘッダーと不一致", e.getMessage());
        }

        System.out.println("ヘッダーを除く物理行: " + (physicalLines.size() - 1));
        System.out.println("先頭の物理行をsplitした列数: " + splitColumns);
        System.out.println("パーサーで読んだ注文: " + orders.size());
        System.out.println("A101の備考: " + orders.get(0).memo().replace("\r\n", " / "));
        System.out.println("6項目を確認");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
