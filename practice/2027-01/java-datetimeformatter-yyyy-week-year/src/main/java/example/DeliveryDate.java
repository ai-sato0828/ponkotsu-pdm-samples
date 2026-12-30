package example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DeliveryDate {
    // 比較用。週に基づく年と、暦の月・日を混ぜている。
    public static String mixed(LocalDate date, Locale locale) {
        return date.format(DateTimeFormatter.ofPattern("YYYY-MM-dd", locale));
    }

    public static String yearOfEra(LocalDate date, Locale locale) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd", locale));
    }

    public static String calendar(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("uuuu-MM-dd", Locale.ROOT));
    }

    public static String dailyFile(LocalDate date) {
        return "delivery-" + date.format(DateTimeFormatter.ISO_LOCAL_DATE) + ".csv";
    }

    public static String isoWeekDate(LocalDate date) {
        return date.format(DateTimeFormatter.ISO_WEEK_DATE);
    }
}
