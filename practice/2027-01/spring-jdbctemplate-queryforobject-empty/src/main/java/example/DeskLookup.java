package example;

import org.springframework.dao.support.DataAccessUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Optional;

public record DeskLookup(JdbcTemplate jdbc) {
    public record Desk(long id, String note) {}

    private static final String NOTE = "select note from desk where code = ?";

    public String requiredNoteColumn(String code) {
        return jdbc.queryForObject(NOTE, String.class, code);
    }

    public Optional<String> wrapColumn(String code) {
        return Optional.ofNullable(requiredNoteColumn(code));
    }

    public Optional<Desk> findDesk(String code) {
        List<Desk> rows = jdbc.query(
                "select id, note from desk where code = ?",
                (rs, index) -> new Desk(rs.getLong("id"), rs.getString("note")),
                code);
        return DataAccessUtils.optionalResult(rows);
    }
}
