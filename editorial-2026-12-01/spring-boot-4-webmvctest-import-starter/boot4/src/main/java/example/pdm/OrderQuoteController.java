package example.pdm;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class OrderQuoteController {
    @GetMapping("/orders/{orderId}/quote")
    ResponseEntity<Map<String, Object>> quote(@PathVariable long orderId, @RequestParam int quantity) {
        if (quantity < 1) {
            return ResponseEntity.badRequest().body(Map.of("code", "QUANTITY_TOO_SMALL"));
        }
        return ResponseEntity.ok(Map.of("orderId", orderId, "totalYen", quantity * 400L));
    }
}
