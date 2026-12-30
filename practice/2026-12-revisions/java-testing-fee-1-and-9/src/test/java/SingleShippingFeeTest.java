import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SingleShippingFeeTest {
    @Test
    void 小計6000円の送料は500円() {
        ShippingFee shippingFee = new ShippingFee();
        assertEquals(500, shippingFee.calculate(6_000));
    }
}
