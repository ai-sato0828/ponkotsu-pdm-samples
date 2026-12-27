import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ExpiredOrderTest {
    private static Order expiredOrder(long id) { return new Order(id, true); }
    private static Order activeOrder(long id) { return new Order(id, false); }

    @Test
    void 期限切れ注文をすべて削除する() {
        List<Order> orders = new ArrayList<>(List.of(
                expiredOrder(1L),
                expiredOrder(2L),
                activeOrder(3L)));

        orders.removeIf(Order::isExpired);

        assertEquals(List.of(3L),
                orders.stream().map(Order::getId).toList());
    }

    private List<Long> remaining(Order... input) {
        List<Order> orders = new ArrayList<>(List.of(input));
        orders.removeIf(Order::isExpired);
        return orders.stream().map(Order::getId).toList();
    }

    @Test
    void 末尾だけ期限切れ() {
        assertEquals(List.of(1L), remaining(activeOrder(1L), expiredOrder(2L)));
    }

    @Test
    void 全件が期限切れ() {
        assertEquals(List.of(), remaining(expiredOrder(1L), expiredOrder(2L)));
    }

    @Test
    void 期限切れなしなら順序も同じ() {
        assertEquals(List.of(2L, 1L), remaining(activeOrder(2L), activeOrder(1L)));
    }

    @Test
    void 入力が空() {
        assertEquals(List.of(), remaining());
    }

    @Test
    void 先頭だけ期限切れ() {
        assertEquals(List.of(2L), remaining(expiredOrder(1L), activeOrder(2L)));
    }
}
