package example;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import static example.PriceQuery.*;
import static org.junit.jupiter.api.Assertions.*;

class PriceQueryTest {
    private Connection db;
    private final LocalDate april30 = LocalDate.of(2027, 4, 30);
    private final Price first = new Price(101, 11, LocalDate.of(2027, 4, 20), 980);
    private final Price revised = new Price(101, 12, LocalDate.of(2027, 4, 20), 940);
    private final Price another = new Price(102, 21, april30, 700);

    @BeforeEach
    void createHistory() throws SQLException {
        db = DriverManager.getConnection("jdbc:h2:mem:");
        try (var s = db.createStatement()) {
            s.execute("""
                    CREATE TABLE price_history(
                        product_id INT NOT NULL, history_id INT PRIMARY KEY,
                        effective_on DATE NOT NULL, price INT NOT NULL
                    )
                    """);
            s.execute("""
                    INSERT INTO price_history VALUES
                        (101, 99, DATE '2027-04-01', 1400),
                        (101, 11, DATE '2027-04-20', 980),
                        (101, 12, DATE '2027-04-20', 940),
                        (101, 13, DATE '2027-05-01', 1100),
                        (102, 21, DATE '2027-04-30', 700),
                        (103, 31, DATE '2027-05-10', 500)
                    """);
        }
    }

    @AfterEach
    void close() throws SQLException {
        db.close();
    }

    @Test
    void maximumDateKeepsBothRowsOnTheLatestDay() throws Exception {
        assertEquals(List.of(first, revised, another), MAX_DATE.asOf(db, april30));
        assertEquals(List.of(first, revised, another), ALL_TIES.asOf(db, april30));
    }

    @Test
    void largestIdBreaksTiesOnlyWithinTheLatestDay() throws Exception {
        assertEquals(List.of(revised, another), ONE.asOf(db, april30));
        assertEquals(List.of(revised), ONE.asOf(db, april30.minusDays(1)));
    }

    @Test
    void filteringAfterRankingLosesTheCurrentPrice() throws Exception {
        assertEquals(List.of(another), LATE_FILTER.asOf(db, april30));
        assertEquals(List.of(revised, another), ONE.asOf(db, april30));
    }

    @Test
    void futureRowsAppearOnTheirEffectiveDate() throws Exception {
        Price may = new Price(101, 13, LocalDate.of(2027, 5, 1), 1100);
        Price newProduct = new Price(103, 31, LocalDate.of(2027, 5, 10), 500);
        assertEquals(List.of(may, another), ONE.asOf(db, may.date()));
        assertEquals(List.of(may, another, newProduct), ONE.asOf(db, newProduct.date()));
    }

    @Test
    void olderHistoryWithHigherIdDoesNotWinAfterTheRevision() throws Exception {
        Price old = new Price(101, 99, LocalDate.of(2027, 4, 1), 1400);
        assertEquals(List.of(), ONE.asOf(db, old.date().minusDays(1)));
        assertEquals(List.of(old), ONE.asOf(db, LocalDate.of(2027, 4, 19)));
        assertEquals(List.of(revised), ONE.asOf(db, LocalDate.of(2027, 4, 20)));
    }
}
