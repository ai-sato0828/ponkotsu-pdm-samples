package info.syachiku.example.quote;

public final class ShippingFeePolicy {
    public int feeFor(int subtotal) {
        return subtotal >= 5_000 ? 0 : 600;
    }
}
