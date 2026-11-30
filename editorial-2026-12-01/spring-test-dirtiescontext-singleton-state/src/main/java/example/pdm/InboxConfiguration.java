package example.pdm;

import java.util.ArrayList;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class InboxConfiguration {
    @Bean
    ShipmentInbox shipmentInbox() {
        return new ShipmentInbox();
    }
}

final class ShipmentInbox {
    private final List<String> orders = new ArrayList<>();

    void submit(String orderId) {
        orders.add(orderId);
    }

    List<String> snapshot() {
        return List.copyOf(orders);
    }

    void reset() {
        orders.clear();
    }
}
