package example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static example.SeatStock.Result.*;
import static org.junit.jupiter.api.Assertions.*;

// 比較用。すべてのテストで先に1席取ると「空席2」のケースを作れない。
class FlatSetupTest {
    private SeatStock stock;

    @BeforeEach
    void prepare() {
        stock = new SeatStock(2);
        assertEquals(ACCEPTED, stock.reserve(1));
    }

    @Test
    void aRequestForTwoStartsWithOnlyOneSeat() {
        assertEquals(1, stock.remaining());
        assertEquals(SHORTAGE, stock.reserve(2));
        assertEquals(1, stock.remaining());
    }
}
