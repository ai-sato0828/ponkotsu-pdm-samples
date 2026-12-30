import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DivisionExamplesTest {
    @Test
    void missingRounding() {
        assertThrows(ArithmeticException.class, () -> {
            BigDecimal one = new BigDecimal("1");
            BigDecimal three = new BigDecimal("3");

            System.out.println(one.divide(three));
        });
    }

    @Test
    void exactOrNot() {
        assertEquals(new BigDecimal("0.125"), BigDecimal.ONE.divide(new BigDecimal("8")));
        assertThrows(ArithmeticException.class, () -> {
            System.out.println(new BigDecimal("1").divide(new BigDecimal("8")));
            // 0.125

            System.out.println(new BigDecimal("1").divide(new BigDecimal("3")));
            // ArithmeticException: Non-terminating decimal expansion
        });
    }

    @Test
    void scale() {
        BigDecimal one = new BigDecimal("1");
        BigDecimal three = new BigDecimal("3");
        BigDecimal result = one.divide(three, 2, RoundingMode.HALF_UP);
        System.out.println(result); // 0.33
        assertEquals(new BigDecimal("0.33"), result);
    }

    @Test
    void tax() {
        BigDecimal unitPrice = new BigDecimal("100");
        BigDecimal taxRate = new BigDecimal("0.08");

        BigDecimal tax = unitPrice.multiply(taxRate)
                .setScale(0, RoundingMode.DOWN);
        assertEquals(new BigDecimal("8"), tax);
    }

    @Test
    void precision() {
        MathContext context = new MathContext(4, RoundingMode.HALF_UP);
        BigDecimal result = new BigDecimal("1234")
                .divide(new BigDecimal("7"), context);

        System.out.println(result); // 176.3
        assertEquals(new BigDecimal("176.3"), result);
    }

    @Test
    void whenToRound() {
        var calculator = new TaxCalculator();
        var price = new BigDecimal("19");
        var rate = new BigDecimal("0.08");
        var first = calculator.calculate(price, rate);
        var second = calculator.calculate(price, rate);
        assertEquals(new BigDecimal("2"), first.add(second));
        assertEquals(new BigDecimal("3"), calculator.calculate(price.add(price), rate));
    }
}
