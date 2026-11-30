package example;

import java.util.Objects;

public class CancelService {
    public enum Status {
        PAID, SHIPPED, CANCELLED
    }

    public record CancelOrder(String orderId, Status status) {
        public CancelOrder {
            if (orderId == null || orderId.isBlank()) {
                throw new IllegalArgumentException("order id is required");
            }
            Objects.requireNonNull(status, "status");
        }
    }

    public static class CancellationRejectedException extends IllegalArgumentException {
        public CancellationRejectedException() {
            super("ORDER_ALREADY_SHIPPED");
        }
    }

    public Status cancel(CancelOrder order) {
        if (order.status() == Status.SHIPPED) {
            throw new CancellationRejectedException();
        }
        return Status.CANCELLED;
    }
}
