package example.shipping;

public final class ShippingFee {
    public enum Member {
        REGULAR, PREMIUM
    }

    public int feeYen(Member member, int subtotalYen) {
        if (subtotalYen < 0) {
            throw new IllegalArgumentException("subtotalYen must not be negative");
        }
        int freeShippingFrom = switch (member) {
            case REGULAR -> 10_000;
            case PREMIUM -> 5_000;
        };
        return subtotalYen >= freeShippingFrom ? 0 : 500;
    }
}
