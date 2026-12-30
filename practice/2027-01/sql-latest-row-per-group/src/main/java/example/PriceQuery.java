package example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public enum PriceQuery {
    MAX_DATE("max-date.sql"),
    ONE("one-price.sql"),
    ALL_TIES("tied-prices.sql"),
    LATE_FILTER("late-filter.sql");

    public record Price(int product, int history, LocalDate date, int yen) {}

    private final String file;

    PriceQuery(String file) {
        this.file = file;
    }

    public List<Price> asOf(Connection db, LocalDate day) throws SQLException, IOException {
        var result = new ArrayList<Price>();
        try (var s = db.prepareStatement(sql())) {
            s.setObject(1, day);
            try (var rows = s.executeQuery()) {
                while (rows.next()) {
                    result.add(new Price(rows.getInt("product_id"), rows.getInt("history_id"),
                            rows.getObject("effective_on", LocalDate.class), rows.getInt("price")));
                }
            }
        }
        return result;
    }

    private String sql() throws IOException {
        try (var input = getClass().getResourceAsStream("/" + file)) {
            if (input == null) {
                throw new IOException("SQLファイルがありません: " + file);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
