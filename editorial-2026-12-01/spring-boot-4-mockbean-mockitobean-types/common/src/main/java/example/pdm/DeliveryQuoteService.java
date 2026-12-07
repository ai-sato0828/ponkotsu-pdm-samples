package example.pdm;

import java.util.OptionalInt;

public class DeliveryQuoteService {
    private final StockGateway stockGateway;
    private final DeliveryGateway deliveryGateway;

    public DeliveryQuoteService(StockGateway stockGateway, DeliveryGateway deliveryGateway) {
        this.stockGateway = stockGateway;
        this.deliveryGateway = deliveryGateway;
    }

    public OptionalInt quoteFee(String sku, int quantity, String postalCode) {
        if (stockGateway.availableQuantity(sku) < quantity) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(deliveryGateway.feeFor(postalCode));
    }
}
