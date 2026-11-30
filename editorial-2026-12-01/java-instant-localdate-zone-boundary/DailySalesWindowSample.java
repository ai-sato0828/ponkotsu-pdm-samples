import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Objects;

public final class DailySalesWindowSample {
    private static final ZoneId TOKYO = ZoneId.of("Asia/Tokyo");

    record Window(Instant fromInclusive, Instant toExclusive) {
        boolean includes(Instant timestamp) {
            return !timestamp.isBefore(fromInclusive) && timestamp.isBefore(toExclusive);
        }
    }

    static LocalDate businessDate(Instant timestamp, ZoneId zone) {
        return timestamp.atZone(zone).toLocalDate();
    }

    static Window dayWindow(LocalDate date, ZoneId zone) {
        return new Window(date.atStartOfDay(zone).toInstant(),
                date.plusDays(1).atStartOfDay(zone).toInstant());
    }

    public static void main(String[] args) {
        Instant lastNov = Instant.parse("2026-11-30T14:59:59Z");
        Instant firstDec = Instant.parse("2026-11-30T15:00:00Z");
        LocalDate day = LocalDate.parse("2026-12-01");
        Window tokyo = dayWindow(day, TOKYO);

        equal(LocalDate.parse("2026-11-30"), businessDate(firstDec, ZoneOffset.UTC));
        equal(LocalDate.parse("2026-11-30"), businessDate(lastNov, TOKYO));
        equal(day, businessDate(firstDec, TOKYO));
        equal(Instant.parse("2026-11-30T15:00:00Z"), tokyo.fromInclusive());
        equal(Instant.parse("2026-12-01T15:00:00Z"), tokyo.toExclusive());
        equal(false, tokyo.includes(lastNov));
        equal(true, tokyo.includes(firstDec));
        equal(true, tokyo.includes(tokyo.toExclusive().minusNanos(1)));
        equal(false, tokyo.includes(tokyo.toExclusive()));

        Window springForward = dayWindow(LocalDate.parse("2026-03-08"),
                ZoneId.of("America/New_York"));
        long hours = Duration.between(
                springForward.fromInclusive(), springForward.toExclusive()).toHours();
        equal(23L, hours);

        System.out.println("同じ瞬間をUTCで分類: " + businessDate(firstDec, ZoneOffset.UTC));
        System.out.println("同じ瞬間をJSTで分類: " + businessDate(firstDec, TOKYO));
        System.out.println("JST 12/1の集計窓: [" + tokyo.fromInclusive() + ", " + tokyo.toExclusive() + ")");
        System.out.println("NYの夏時間開始日の集計窓: " + hours + "時間");
        System.out.println("10項目を確認");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
