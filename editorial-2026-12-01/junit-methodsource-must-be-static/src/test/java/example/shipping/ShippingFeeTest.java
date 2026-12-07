package example.shipping;

import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import example.shipping.ShippingFee.Member;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ShippingFeeTest {
    @ParameterizedTest(name = "{0}, subtotal={1}, fee={2}")
    @MethodSource("cases")
    void chargesFeeBelowFreeShippingThreshold(Member member, int subtotalYen, int expectedYen) {
        assertEquals(expectedYen, new ShippingFee().feeYen(member, subtotalYen));
    }

    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of(Member.REGULAR, 9_999, 500),
                Arguments.of(Member.REGULAR, 10_000, 0),
                Arguments.of(Member.PREMIUM, 4_999, 500),
                Arguments.of(Member.PREMIUM, 5_000, 0)
        );
    }
}
