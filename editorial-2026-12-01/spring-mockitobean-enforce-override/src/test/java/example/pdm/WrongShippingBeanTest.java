package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringJUnitConfig(ShippingConfiguration.class)
class WrongShippingBeanTest {
    @MockitoBean(name = "shipingRates")
    ShippingRates mock;

    @Autowired
    OrderQuote quote;

    @Test
    void mockPassesInIsolationButRealServiceStillChargesFiveHundred() {
        when(mock.yenFor("TOKYO")).thenReturn(100);
        assertThat(mock.yenFor("TOKYO")).isEqualTo(100);
        assertThat(quote.shippingYen("TOKYO")).isEqualTo(500);
    }
}
