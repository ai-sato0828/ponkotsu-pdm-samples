package example;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class PatchMemoController {
    private Order stored = new Order("置き配不可");

    @GetMapping("/orders/1")
    public Order get() {
        return stored;
    }

    @PatchMapping("/before/orders/1")
    public Order replaceFromRequest(@RequestBody PatchForm input) {
        stored = new Order(input.memo());
        return stored;
    }

    @PatchMapping("/orders/1")
    public Order patch(@RequestBody JsonNode input) {
        if (!input.isObject()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected JSON object");
        }

        if (!input.has("memo")) {
            return stored;
        }

        JsonNode memo = input.get("memo");
        if (memo.isNull()) {
            stored = new Order(null);
        } else if (memo.isTextual()) {
            stored = new Order(memo.textValue());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected text or null");
        }
        return stored;
    }

    public record Order(String memo) {}
    public record PatchForm(String memo) {}
}
