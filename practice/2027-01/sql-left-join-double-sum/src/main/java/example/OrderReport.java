package example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public enum OrderReport {
    JOIN_FIRST("join-first.sql"),
    DISTINCT_AMOUNTS("distinct-amounts.sql"),
    SUM_FIRST("sum-first.sql");

    public record Total(int orderId, long billed, long paid) {}

    private final String file;

    OrderReport(String file) {
        this.file = file;
    }

    public List<Total> totals(Connection db) throws SQLException, IOException {
        var result = new ArrayList<Total>();
        try (var s = db.createStatement(); var rows = s.executeQuery(sql(file))) {
            while (rows.next()) {
                result.add(new Total(rows.getInt("order_id"),
                        rows.getObject("billed", Long.class), rows.getObject("paid", Long.class)));
            }
        }
        return result;
    }

    public static String sql(String file) throws IOException {
        try (var input = OrderReport.class.getResourceAsStream("/" + file)) {
            if (input == null) {
                throw new IOException("SQLファイルがありません: " + file);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
