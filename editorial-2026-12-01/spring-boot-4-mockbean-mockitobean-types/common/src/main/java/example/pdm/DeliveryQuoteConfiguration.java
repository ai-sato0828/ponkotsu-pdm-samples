package example.pdm;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class DeliveryQuoteConfiguration {
    @Bean
    StockGateway stockGateway() {
        return sku -> 10;
    }

    @Bean
    DeliveryGateway deliveryGateway() {
        return postalCode -> 880;
    }

    @Bean
    DeliveryQuoteService deliveryQuoteService(StockGateway stockGateway, DeliveryGateway deliveryGateway) {
        return new DeliveryQuoteService(stockGateway, deliveryGateway);
    }
}
