package lesson;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PeekExamplesTest {
    static final String SENT = "SENT";
    static final class Order {
        private final int id;
        private String status;
        Order(int id, String status) { this.id = id; this.status = status; }
        int getId() { return id; }
        boolean isPending() { return "PENDING".equals(status); }
        void setStatus(String value) { status = value; }
        void changeStatus(String value) { status = value; }
    }
    record OrderDto(int id) {}
    OrderDto toDto(Order order) { return new OrderDto(order.getId()); }

    static final class RecordingOrders {
        final List<Integer> saved = new ArrayList<>();
        void save(Order order) { saved.add(order.getId()); }
    }
    static final class RecordingLog {
        final List<String> lines = new ArrayList<>();
        void debug(String text, int id) { lines.add(text.replace("{}", String.valueOf(id))); }
    }
    private final List<Order> orders = List.of(
            new Order(1, "PENDING"), new Order(2, SENT), new Order(3, "PENDING"));
    private final RecordingOrders orderRepository = new RecordingOrders();
    private final RecordingLog log = new RecordingLog();
    private final List<String> seen = new ArrayList<>();
    void recordAccess(String value) { seen.add(value); }

    @Test
    void noTerminal() {
        List.of("A", "B").stream()
                .peek(System.out::println);

        System.out.println("done");
        orders.stream().peek(orderRepository::save);
        assertTrue(orderRepository.saved.isEmpty());
    }

    @Test
    void collectBoth() {
        List<String> result = List.of("A", "B").stream()
                .peek(System.out::println)
                .map(String::toLowerCase)
                .toList();
        assertEquals(List.of("a", "b"), result);
    }

    @Test
    void shortCircuit() {
        Optional<String> result = List.of("A", "B", "C").stream()
                .peek(value ->
                        System.out.println("peek: " + value))
                .filter(value -> value.equals("B"))
                .findFirst();
        assertEquals(Optional.of("B"), result);
    }

    @Test
    void limitTen() {
        List<String> values = IntStream.rangeClosed(1, 12).mapToObj(Integer::toString).toList();
        List<String> result = values.stream()
                .peek(this::recordAccess)
                .limit(10)
                .toList();
        assertEquals(values.subList(0, 10), result);
        assertEquals(result, seen); // この逐次実行で観察した値
    }

    @Test
    void saveWithPeek() {
        List<Order> result = orders.stream()
                .filter(Order::isPending)
                .peek(orderRepository::save)
                .toList();
        assertEquals(2, result.size());
        assertEquals(List.of(1, 3), orderRepository.saved);
    }

    @Test
    void saveExplicitly() {
        List<Order> pendingOrders = orders.stream()
                .filter(Order::isPending)
                .toList();

        for (Order order : pendingOrders) {
            orderRepository.save(order);
        }
        assertEquals(List.of(1, 3), orderRepository.saved);
    }

    @Test
    void whenOnlyOneIsRequested() {
        Order first = orders.stream()
                .filter(Order::isPending)
                .peek(orderRepository::save)
                .findFirst().orElseThrow();

        assertEquals(1, first.getId());
        assertEquals(List.of(1), orderRepository.saved);
    }

    @Test
    void convertToDto() {
        List<OrderDto> dtos = orders.stream()
                .map(order -> toDto(order))
                .toList();
        assertEquals(List.of(new OrderDto(1), new OrderDto(2), new OrderDto(3)), dtos);
    }

    @Test
    void mutateWithPeek() {
        orders.stream()
                .peek(order -> order.setStatus("SENT"))
                .toList();
        assertTrue(orders.stream().allMatch(order -> SENT.equals(order.status)));
    }

    @Test
    void mutateExplicitly() {
        orders.forEach(order -> order.changeStatus(SENT));
        assertTrue(orders.stream().allMatch(order -> SENT.equals(order.status)));
    }

    @Test
    void inspectMapping() {
        List<OrderDto> result = orders.stream()
                .peek(order ->
                        log.debug("変換前 orderId={}", order.getId()))
                .map(this::toDto)
                .peek(dto ->
                        log.debug("変換後 orderId={}", dto.id()))
                .toList();
        assertEquals(3, result.size());
        assertEquals(List.of("変換前 orderId=1", "変換後 orderId=1",
                "変換前 orderId=2", "変換後 orderId=2",
                "変換前 orderId=3", "変換後 orderId=3"), log.lines);
    }

    @Test
    void countConsumesStream() {
        List<String> values = List.of("A", "B");
        Stream<String> stream = values.stream()
                .peek(System.out::println);

        long count = stream.count();
        assertEquals(2, count);
        assertThrows(IllegalStateException.class, stream::toList);
    }
}
