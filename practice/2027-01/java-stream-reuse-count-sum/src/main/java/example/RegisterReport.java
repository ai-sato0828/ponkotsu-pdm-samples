package example;

import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.stream.IntStream;

public final class RegisterReport {
    public record Entry(int yen, boolean cancelled) {}
    public record Totals(long count, long yen) {}
    public record Detail(List<Entry> rows, Totals totals) {}

    private static IntStream amounts(List<Entry> entries) {
        return entries.stream()
                .filter(entry -> !entry.cancelled())
                .mapToInt(Entry::yen);
    }

    // 比較用。count()が消費したストリームをもう一度使う。
    public static Totals reuse(List<Entry> entries) {
        IntStream stream = amounts(entries);
        long count = stream.count();
        long total = stream.asLongStream().sum();
        return new Totals(count, total);
    }

    public static Totals twoPasses(List<Entry> entries) {
        long count = amounts(entries).count();
        long total = amounts(entries).asLongStream().sum();
        return new Totals(count, total);
    }

    public static Totals summarize(List<Entry> entries) {
        IntSummaryStatistics stats = amounts(entries).summaryStatistics();
        return new Totals(stats.getCount(), stats.getSum());
    }

    public static Detail withRows(List<Entry> entries) {
        List<Entry> rows = entries.stream().filter(entry -> !entry.cancelled()).toList();
        long total = rows.stream().mapToLong(Entry::yen).sum();
        return new Detail(rows, new Totals(rows.size(), total));
    }
}
