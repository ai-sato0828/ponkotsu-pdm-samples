package example;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVPrinter;

import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

public final class ShipmentCsv {
    public record Shipment(String id, String item, String memo) {
        public Shipment {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(item, "item");
            Objects.requireNonNull(memo, "memo");
        }
    }

    // 比較用。値の中にあるカンマや改行を区別できない。
    public static String joinRow(Shipment row) {
        return String.join(",", row.id(), row.item(), row.memo()) + "\r\n";
    }

    public static byte[] export(List<Shipment> rows) throws IOException {
        StringWriter text = new StringWriter();
        try (CSVPrinter csv = new CSVPrinter(text, CSVFormat.RFC4180)) {
            csv.printRecord("id", "item", "memo");
            for (Shipment row : rows) {
                csv.printRecord(row.id(), row.item(), row.memo());
            }
        }
        return text.toString().getBytes(StandardCharsets.UTF_8);
    }
}
