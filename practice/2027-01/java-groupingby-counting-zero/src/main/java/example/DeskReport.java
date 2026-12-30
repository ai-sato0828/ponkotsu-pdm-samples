package example;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.filtering;
import static java.util.stream.Collectors.groupingBy;

public final class DeskReport {
    public enum Desk { EAST, WEST, NORTH }

    public record Ticket(Desk desk, boolean open) {
        public Ticket {
            Objects.requireNonNull(desk, "受付窓口が未設定です");
        }
    }

    public static Map<Desk, Long> openOnly(List<Ticket> tickets) {
        return tickets.stream()
                .filter(Ticket::open)
                .collect(groupingBy(Ticket::desk, counting()));
    }

    public static Map<Desk, Long> seenDesks(List<Ticket> tickets) {
        return tickets.stream()
                .collect(groupingBy(Ticket::desk, filtering(Ticket::open, counting())));
    }

    public static Map<Desk, Long> allDesks(List<Ticket> tickets) {
        Map<Desk, Long> counts = openOnly(tickets);
        Map<Desk, Long> report = new EnumMap<>(Desk.class);
        for (Desk desk : Desk.values()) {
            report.put(desk, counts.getOrDefault(desk, 0L));
        }
        return report;
    }
}
