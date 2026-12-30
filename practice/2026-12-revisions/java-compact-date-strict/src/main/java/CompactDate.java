import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class CompactDate {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter
            .ofPattern("uuuuMMdd", Locale.ROOT)
            .withResolverStyle(ResolverStyle.STRICT);

    public static LocalDate parse(String input) {
        if (input == null || !input.matches("[0-9]{8}")) {
            throw new IllegalArgumentException("日付は半角数字8桁で入力してください");
        }
        return LocalDate.parse(input, FORMAT);
    }
}
