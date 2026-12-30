import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;

public class InquiryRepository {
    private final DataSource source;
    private final String sql;

    public InquiryRepository(DataSource source) throws IOException {
        this.source = source;
        try (var stream = InquiryRepository.class.getResourceAsStream("/find.sql")) {
            if (stream == null) throw new IOException("find.sql がありません");
            sql = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public List<Inquiry> findByStatus(String status) throws SQLException {
        try (var connection = source.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            var items = new ArrayList<Inquiry>();
            try (var rows = statement.executeQuery()) {
                while (rows.next()) {
                    items.add(new Inquiry(rows.getInt("id"), rows.getString("title"),
                            rows.getString("status")));
                }
            }
            return List.copyOf(items);
        }
    }
}
