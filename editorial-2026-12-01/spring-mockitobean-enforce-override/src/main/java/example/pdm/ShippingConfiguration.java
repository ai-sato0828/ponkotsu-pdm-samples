package example.pdm;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ShippingConfiguration {
    @Bean("shippingRates")
    ShippingRates shippingRates() {
        return zone -> 500;
    }

    @Bean
    OrderQuote orderQuote(@Qualifier("shippingRates") ShippingRates rates) {
        return new OrderQuote(rates);
    }
}

interface ShippingRates {
    int yenFor(String zone);
}

record OrderQuote(ShippingRates rates) {
    int shippingYen(String zone) {
        return rates.yenFor(zone);
    }
}
