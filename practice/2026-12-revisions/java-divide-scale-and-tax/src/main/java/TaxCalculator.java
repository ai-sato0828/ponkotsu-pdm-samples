import java.math.BigDecimal;
import java.math.RoundingMode;

final class TaxCalculator {
    private static final int MONEY_SCALE = 0;
    private static final RoundingMode TAX_ROUNDING = RoundingMode.DOWN;

    BigDecimal calculate(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate)
                .setScale(MONEY_SCALE, TAX_ROUNDING);
    }
}
