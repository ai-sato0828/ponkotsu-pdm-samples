package example.pdm;

import java.util.OptionalInt;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringBootTest(classes = DeliveryQuoteConfiguration.class)
@MockitoBean(types = {StockGateway.class, DeliveryGateway.class})
class DeliveryQuoteServiceTest {
    @Autowired
    DeliveryQuoteService service;
    @Autowired
    StockGateway stockGateway;
    @Autowired
    DeliveryGateway deliveryGateway;

    @Test
    void returnsMockedFeeWhenStockIsSufficient() {
        when(stockGateway.availableQuantity("MUG-001")).thenReturn(3);
        when(deliveryGateway.feeFor("100-0001")).thenReturn(450);

        assertEquals(OptionalInt.of(450), service.quoteFee("MUG-001", 2, "100-0001"));
        verify(stockGateway).availableQuantity("MUG-001");
        verify(deliveryGateway).feeFor("100-0001");
    }

    @Test
    void skipsDeliveryWhenStockIsInsufficient() {
        when(stockGateway.availableQuantity("MUG-001")).thenReturn(1);

        assertEquals(OptionalInt.empty(), service.quoteFee("MUG-001", 2, "100-0001"));
        verify(stockGateway).availableQuantity("MUG-001");
        verifyNoInteractions(deliveryGateway);
    }
}
