package example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static example.SeatStock.Result.*;
import static org.junit.jupiter.api.Assertions.*;

class SeatStockTest {
    private final List<String> setup = new ArrayList<>();
    private SeatStock stock;

    @BeforeEach
    void openTwoSeats() {
        stock = new SeatStock(2);
        setup.add("open");
    }

    @Test
    void startsWithTwoSeats() {
        assertEquals(List.of("open"), setup);
        assertEquals(2, stock.remaining());
    }

    @Nested
    class NoReservations {
        @ParameterizedTest
        @CsvSource({
                "0, INVALID_QUANTITY, 2",
                "1, ACCEPTED,         1",
                "2, ACCEPTED,         0",
                "3, SHORTAGE,         2"
        })
        void quantityBoundary(int requested, SeatStock.Result expected, int left) {
            assertEquals(List.of("open"), setup);
            assertEquals(2, stock.remaining());
            assertEquals(expected, stock.reserve(requested));
            assertEquals(left, stock.remaining());
        }
    }

    @Nested
    class OneReserved {
        @BeforeEach
        void reserveOne() {
            assertEquals(ACCEPTED, stock.reserve(1));
            setup.add("reserve");
        }

        @Test
        void acceptsTheLastSeat() {
            assertEquals(List.of("open", "reserve"), setup);
            assertEquals(1, stock.remaining());
            assertEquals(ACCEPTED, stock.reserve(1));
            assertEquals(0, stock.remaining());
        }

        @Test
        void rejectsTwoWithoutChangingStock() {
            assertEquals(List.of("open", "reserve"), setup);
            assertEquals(1, stock.remaining());
            assertEquals(SHORTAGE, stock.reserve(2));
            assertEquals(1, stock.remaining());
        }
    }

    @Nested
    class Closed {
        @BeforeEach
        void close() {
            stock.close();
            setup.add("close");
        }

        @Test
        void rejectsEvenOneWithBothSeatsFree() {
            assertEquals(List.of("open", "close"), setup);
            assertEquals(2, stock.remaining());
            assertEquals(CLOSED, stock.reserve(1));
            assertEquals(2, stock.remaining());
        }
    }
}
