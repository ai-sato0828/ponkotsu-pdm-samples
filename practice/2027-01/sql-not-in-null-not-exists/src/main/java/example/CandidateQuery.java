package example;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public enum CandidateQuery {
    NOT_IN("not-in.sql"),
    FILTERED_LIST("filtered-list.sql"),
    NOT_EXISTS("not-exists.sql"),
    KNOWN_ONLY("known-only.sql");

    private final String file;

    CandidateQuery(String file) {
        this.file = file;
    }

    public List<Integer> rowIds(Connection db) throws SQLException, IOException {
        var result = new ArrayList<Integer>();
        try (var statement = db.createStatement();
             var rows = statement.executeQuery(sql())) {
            while (rows.next()) {
                result.add(rows.getInt("row_id"));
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
