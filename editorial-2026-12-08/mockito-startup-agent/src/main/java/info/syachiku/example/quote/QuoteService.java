package info.syachiku.example.quote;

public final class QuoteService {
    private final ShippingFeePolicy shippingFeePolicy;

    public QuoteService(ShippingFeePolicy shippingFeePolicy) {
        this.shippingFeePolicy = shippingFeePolicy;
    }

    public int totalFor(int subtotal) {
        return subtotal + shippingFeePolicy.feeFor(subtotal);
    }
}
