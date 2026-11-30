package example;

import java.util.ArrayList;
import java.util.List;
import org.springframework.context.event.EventListener;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

public class OrderEvents {
    private final List<Long> immediately = new ArrayList<>();
    private final List<Long> afterCommit = new ArrayList<>();

    public record OrderCreated(long orderId) {}

    @EventListener
    public void recordImmediately(OrderCreated event) {
        immediately.add(event.orderId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void recordAfterCommit(OrderCreated event) {
        afterCommit.add(event.orderId());
    }

    public List<Long> immediately() {
        return List.copyOf(immediately);
    }

    public List<Long> afterCommit() {
        return List.copyOf(afterCommit);
    }
}
