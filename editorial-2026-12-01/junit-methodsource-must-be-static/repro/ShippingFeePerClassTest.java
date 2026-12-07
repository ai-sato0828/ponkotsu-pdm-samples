package example.shipping;

import java.util.stream.Stream;

import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import example.shipping.ShippingFee.Member;

import static org.junit.jupiter.api.Assertions.assertEquals;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ShippingFeePerClassTest {
    @ParameterizedTest(name = "{0}, subtotal={1}, fee={2}")
    @MethodSource("cases")
    void chargesFeeBelowFreeShippingThreshold(Member member, int subtotalYen, int expectedYen) {
        assertEquals(expectedYen, new ShippingFee().feeYen(member, subtotalYen));
    }

    Stream<Arguments> cases() {
        return ShippingFeeTest.cases();
    }
}
