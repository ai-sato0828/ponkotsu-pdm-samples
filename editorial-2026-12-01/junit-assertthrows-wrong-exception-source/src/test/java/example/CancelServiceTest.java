package example;

import org.junit.jupiter.api.Test;

import static example.CancelService.Status.*;
import static org.junit.jupiter.api.Assertions.*;

class CancelServiceTest {
    private final CancelService service = new CancelService();

    @Test
    void broadAssertionPassesButCapturedExceptionIsFromInputConstruction() {
        var caught = assertThrows(IllegalArgumentException.class, () -> {
            var order = new CancelService.CancelOrder("", SHIPPED);
            service.cancel(order);
        });

        assertEquals(IllegalArgumentException.class, caught.getClass());
        assertEquals("order id is required", caught.getMessage());
    }

    @Test
    void rejectsCancellationOfShippedOrder() {
        var order = new CancelService.CancelOrder("O-100", SHIPPED);

        var caught = assertThrows(CancelService.CancellationRejectedException.class,
                () -> service.cancel(order));

        assertEquals("ORDER_ALREADY_SHIPPED", caught.getMessage());
    }

    @Test
    void paidOrderCanBeCancelled() {
        var order = new CancelService.CancelOrder("O-101", PAID);
        assertEquals(CANCELLED, service.cancel(order));
    }

    @Test
    void blankOrderIdHasItsOwnContract() {
        var caught = assertThrows(IllegalArgumentException.class,
                () -> new CancelService.CancelOrder("", PAID));
        assertEquals("order id is required", caught.getMessage());
    }
}
