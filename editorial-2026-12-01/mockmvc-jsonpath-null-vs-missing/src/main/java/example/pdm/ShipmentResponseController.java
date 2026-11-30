package example.pdm;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ShipmentResponseController {
    @GetMapping(path = "/shipments/{id}", produces = "application/json")
    String shipment(@PathVariable int id) {
        return switch (id) {
            case 101 -> "{\"id\":101}";
            case 102 -> "{\"id\":102,\"trackingNumber\":null}";
            default -> "{\"id\":103,\"trackingNumber\":\"TEST-103\"}";
        };
    }
}
