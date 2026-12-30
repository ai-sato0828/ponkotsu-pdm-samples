package example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class SlipText {
    private static final DateTimeFormatter JAPANESE =
            DateTimeFormatter.ofPattern("uuuu年M月d日", Locale.JAPAN);

    public String original(LocalDate dueOn, boolean allowed) {
        return dueOn + suffix(allowed);
    }

    public String changeB(LocalDate dueOn, boolean allowed) {
        return dueOn.format(JAPANESE) + suffix(allowed);
    }

    private String suffix(boolean allowed) {
        return allowed ? " 延長可" : " 延長不可";
    }
}
