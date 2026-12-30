package example;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class UnitPrice {
    // 比較用。入力をいったんdoubleにしてから、その値を正確に十進数にする。
    public static BigDecimal viaDouble(String input) {
        return new BigDecimal(Double.parseDouble(input));
    }

    public static BigDecimal fromText(String input) {
        return new BigDecimal(input);
    }

    public static BigDecimal fromLegacyDouble(double value) {
        return BigDecimal.valueOf(value);
    }

    public static BigDecimal toCents(BigDecimal price) {
        return price.setScale(2, RoundingMode.HALF_UP);
    }
}
