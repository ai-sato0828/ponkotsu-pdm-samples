package example;

import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

public final class OrderLog {
    @ToString
    static class Order {
        final int id = 42;
        final List<Line> lines = new ArrayList<>();
    }

    @ToString
    static class Line {
        final int id = 7;
        Order order;
    }

    @ToString
    static class ShortOrder {
        final int id = 42;
        final List<ShortLine> lines = new ArrayList<>();
    }

    @ToString
    static class ShortLine {
        final int id = 7;
        @ToString.Exclude
        ShortOrder order;
        String memo = "sample-note";
    }

    @ToString(onlyExplicitlyIncluded = true)
    static class OrderSummary {
        @ToString.Include
        final int id = 42;
        final List<LineSummary> lines = new ArrayList<>();

        @ToString.Include
        int lineCount() {
            return lines.size();
        }
    }

    @ToString(onlyExplicitlyIncluded = true)
    static class LineSummary {
        @ToString.Include
        final int id = 7;
        OrderSummary order;
        String memo = "sample-note";
    }
}
