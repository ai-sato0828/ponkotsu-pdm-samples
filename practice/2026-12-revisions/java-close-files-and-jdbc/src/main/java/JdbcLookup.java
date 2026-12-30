import java.sql.*;
import java.util.Optional;
import javax.sql.DataSource;

final class JdbcLookup {
    private static final String SQL = "select label from records where user_id = ?";

    Optional<String> lookup(DataSource dataSource, String userId) throws SQLException {
        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(SQL)) {
            statement.setString(1, userId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : Optional.empty();
            }
        }
    }

    private Optional<String> map(ResultSet row) throws SQLException {
        return Optional.of(row.getString("label"));
    }
}
