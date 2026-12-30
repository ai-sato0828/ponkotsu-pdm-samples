package example;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;

import static example.CandidateQuery.*;
import static org.junit.jupiter.api.Assertions.*;

class CandidateQueryTest {
    private Connection db;

    @BeforeEach
    void createData() throws SQLException {
        db = DriverManager.getConnection("jdbc:h2:mem:");
        try (var s = db.createStatement()) {
            s.execute("CREATE TABLE candidates(row_id INT PRIMARY KEY, customer_no INT)");
            s.execute("INSERT INTO candidates VALUES (1, 10), (2, 20), (3, NULL)");
            s.execute("CREATE TABLE exclusions(customer_no INT)");
            s.execute("INSERT INTO exclusions VALUES (10), (NULL)");
        }
    }

    @AfterEach
    void close() throws SQLException {
        db.close();
    }

    @Test
    void compareAllFourConditions() throws Exception {
        assertEquals(List.of(), NOT_IN.rowIds(db));
        assertEquals(List.of(2), FILTERED_LIST.rowIds(db));
        assertEquals(List.of(2, 3), NOT_EXISTS.rowIds(db));
        assertEquals(List.of(2), KNOWN_ONLY.rowIds(db));
    }

    @Test
    void seeFalseAndUnknownBeforeFiltering() throws SQLException {
        String sql = """
                SELECT row_id, customer_no NOT IN (
                    SELECT customer_no FROM exclusions
                ) AS eligible
                FROM candidates ORDER BY row_id
                """;
        try (var s = db.createStatement(); var rows = s.executeQuery(sql)) {
            assertTrue(rows.next());
            assertEquals(Boolean.FALSE, rows.getObject("eligible", Boolean.class));
            for (int id : List.of(2, 3)) {
                assertTrue(rows.next());
                assertEquals(id, rows.getInt("row_id"));
                assertNull(rows.getObject("eligible", Boolean.class));
            }
            assertFalse(rows.next());
        }
    }

    @Test
    void noNullOnRightStillLeavesTheOuterNullToDecide() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("DELETE FROM exclusions WHERE customer_no IS NULL");
        }
        assertEquals(List.of(2), NOT_IN.rowIds(db));
        assertEquals(List.of(2), FILTERED_LIST.rowIds(db));
        assertEquals(List.of(2, 3), NOT_EXISTS.rowIds(db));
        assertEquals(List.of(2), KNOWN_ONLY.rowIds(db));
    }

    @Test
    void onlyNullOnRightLeavesAnEmptyFilteredList() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("DELETE FROM exclusions WHERE customer_no IS NOT NULL");
        }
        assertEquals(List.of(), NOT_IN.rowIds(db));
        assertEquals(List.of(1, 2, 3), FILTERED_LIST.rowIds(db));
        assertEquals(List.of(1, 2, 3), NOT_EXISTS.rowIds(db));
        assertEquals(List.of(1, 2), KNOWN_ONLY.rowIds(db));
    }

    @Test
    void noExclusionsAtAll() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("DELETE FROM exclusions");
        }
        assertEquals(List.of(1, 2, 3), NOT_IN.rowIds(db));
        assertEquals(List.of(1, 2, 3), FILTERED_LIST.rowIds(db));
        assertEquals(List.of(1, 2, 3), NOT_EXISTS.rowIds(db));
        assertEquals(List.of(1, 2), KNOWN_ONLY.rowIds(db));
    }
}
