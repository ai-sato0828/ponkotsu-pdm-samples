package example;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static example.OrderReport.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderReportTest {
    private Connection db;

    @BeforeEach
    void createOrders() throws SQLException {
        db = DriverManager.getConnection("jdbc:h2:mem:");
        try (var s = db.createStatement()) {
            s.execute("CREATE TABLE orders(order_id INT PRIMARY KEY)");
            s.execute("CREATE TABLE lines(line_id INT PRIMARY KEY, "
                    + "order_id INT NOT NULL REFERENCES orders, amount INT NOT NULL)");
            s.execute("CREATE TABLE payments(payment_id INT PRIMARY KEY, "
                    + "order_id INT NOT NULL REFERENCES orders, amount INT NOT NULL)");
            s.execute("INSERT INTO orders VALUES (501), (502), (503), (504)");
            s.execute("INSERT INTO lines VALUES (1,501,400), (2,501,600), (3,502,800)");
            s.execute("INSERT INTO payments VALUES (11,501,500), (12,501,500), (13,503,200)");
        }
    }

    @AfterEach
    void close() throws SQLException {
        db.close();
    }

    @Test
    void observeTheFourPairsBeforeGrouping() throws Exception {
        var pairs = new ArrayList<List<Integer>>();
        try (var s = db.createStatement(); var rows = s.executeQuery(sql("all-pairs.sql"))) {
            while (rows.next()) {
                pairs.add(List.of(rows.getInt("line_id"), rows.getInt("billed"),
                        rows.getInt("payment_id"), rows.getInt("paid")));
            }
        }
        assertEquals(List.of(
                List.of(1, 400, 11, 500), List.of(1, 400, 12, 500),
                List.of(2, 600, 11, 500), List.of(2, 600, 12, 500)), pairs);
    }

    @Test
    void distinctDropsASeparatePaymentOfTheSameAmount() throws Exception {
        assertEquals(new Total(501, 2000, 2000), JOIN_FIRST.totals(db).get(0));
        assertEquals(new Total(501, 1000, 500), DISTINCT_AMOUNTS.totals(db).get(0));
        assertEquals(new Total(501, 1000, 1000), SUM_FIRST.totals(db).get(0));
    }

    @Test
    void keepEveryOrderEvenWhenOneSideIsMissing() throws Exception {
        assertEquals(List.of(
                new Total(501, 1000, 1000),
                new Total(502, 800, 0),
                new Total(503, 0, 200),
                new Total(504, 0, 0)), SUM_FIRST.totals(db));
    }

    @Test
    void anotherPaymentMustNotChangeBilledAmount() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("INSERT INTO payments VALUES (14,501,200)");
        }
        assertEquals(new Total(501, 3000, 2400), JOIN_FIRST.totals(db).get(0));
        assertEquals(new Total(501, 1000, 1200), SUM_FIRST.totals(db).get(0));
    }

    @Test
    void anotherLineOfTheSameAmountMustBeCounted() throws Exception {
        try (var s = db.createStatement()) {
            s.execute("INSERT INTO lines VALUES (4,501,400)");
        }
        assertEquals(new Total(501, 1000, 500), DISTINCT_AMOUNTS.totals(db).get(0));
        assertEquals(new Total(501, 1400, 1000), SUM_FIRST.totals(db).get(0));
    }
}
