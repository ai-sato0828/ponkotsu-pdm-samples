import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public final class ShipmentSortSample {
    record Shipment(String orderId, LocalDate shippedOn) {}

    private static final Comparator<Shipment> WRONG =
            Comparator.comparing(Shipment::shippedOn,
                    Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
                    .reversed();

    private static final Comparator<Shipment> RIGHT = Comparator
            .comparing(Shipment::shippedOn,
                    Comparator.nullsLast(Comparator.<LocalDate>reverseOrder()))
            .thenComparing(Shipment::orderId);

    public static void main(String[] args) {
        var shipments = List.of(
                new Shipment("A102", LocalDate.parse("2026-12-01")),
                new Shipment("P020", null),
                new Shipment("A103", LocalDate.parse("2026-12-02")),
                new Shipment("A101", LocalDate.parse("2026-12-01")),
                new Shipment("P010", null));

        var wrong = orderIds(shipments, WRONG);
        var right = orderIds(shipments, RIGHT);
        var pending = shipments.stream().filter(row -> row.shippedOn() == null).toList();
        equal(List.of("P020", "P010", "A103", "A102", "A101"), wrong);
        equal(List.of("A103", "A101", "A102", "P010", "P020"), right);
        equal(List.of("P010", "P020"), orderIds(pending, RIGHT));
        equal(List.of(), orderIds(List.of(), RIGHT));

        System.out.println("比較器全体を反転: " + wrong);
        System.out.println("日付の大小だけを反転: " + right);
        System.out.println("未出荷だけ: " + orderIds(pending, RIGHT));
        System.out.println("4項目を確認");
    }

    private static List<String> orderIds(List<Shipment> rows, Comparator<Shipment> order) {
        return rows.stream().sorted(order).map(Shipment::orderId).toList();
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
