import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.ParseException;
import java.text.ParsePosition;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class ParseWholeAmountSample {
    private static final Pattern SUPPORTED_AMOUNT = Pattern.compile(
            "(?:0|[1-9][0-9]*|[1-9][0-9]{0,2}(?:,[0-9]{3})+)(?:\\.[0-9]{1,2})?");

    private static DecimalFormat parser() {
        var format = new DecimalFormat("#,##0.00",
                DecimalFormatSymbols.getInstance(Locale.US));
        format.setParseBigDecimal(true);
        return format;
    }

    static BigDecimal readWholeNumber(String input) {
        ParsePosition position = new ParsePosition(0);
        Number parsed = parser().parse(input, position);
        if (!(parsed instanceof BigDecimal decimal) || position.getIndex() != input.length()) {
            throw new IllegalArgumentException("金額を末尾まで読めない");
        }
        return decimal;
    }

    static BigDecimal readOrderAmount(String input) {
        if (!SUPPORTED_AMOUNT.matcher(input).matches()) {
            throw new IllegalArgumentException("取込の金額書式に一致しない");
        }
        return readWholeNumber(input);
    }

    public static void main(String[] args) throws ParseException {
        String bad = "1,234.50円";
        ParsePosition position = new ParsePosition(0);
        equal(new BigDecimal("1234.50"), parser().parse(bad));
        equal(new BigDecimal("1234.50"), parser().parse(bad, position));
        equal(8, position.getIndex());
        rejected(() -> readWholeNumber(bad));
        equal(new BigDecimal("1234.50"), readOrderAmount("1,234.50"));
        equal(new BigDecimal("12.3"), readOrderAmount("12.3"));
        equal(new BigDecimal("1234"), readWholeNumber("12,34"));
        rejected(() -> readOrderAmount("12,34"));
        rejected(() -> readOrderAmount("1.234"));
        rejected(() -> readWholeNumber("NaN"));

        System.out.println("曖昧な入力のparse結果: " + parser().parse(bad));
        System.out.println("読んだ文字数: " + position.getIndex() + " / " + bad.length());
        System.out.println("正常値: " + readOrderAmount("1,234.50"));
        System.out.println("10項目を確認");
    }

    private static void rejected(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("不正な金額が受理された");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
