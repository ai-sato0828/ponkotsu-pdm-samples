package example;

import java.util.List;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class OrderApplication {
    @Controller
    public static class OrderController {
        private final OrderService orderService = new OrderService();

        @GetMapping("/orders")
        public String list(
                @RequestParam String status,
                Model model) {
            model.addAttribute("orders", orderService.findByStatus(status));
            return "orders/list";
        }

        @GetMapping("/orders/{orderId}")
        public String detail(
                @PathVariable long orderId,
                Model model) {
            model.addAttribute("order", orderService.find(orderId));
            return "orders/detail";
        }

        public record OrderRequest(
                @NotNull Long customerId,
                @Min(1) Integer quantity) {
        }

        @PostMapping("/api/orders")
        public ResponseEntity<OrderResponse> create(
                @Valid @RequestBody OrderRequest request) {
            return ResponseEntity.ok(orderService.create(request));
        }
    }

    public record OrderResponse(long id, String status) {}

    // 400 と正常応答だけを試すための、外部へ接続しないテスト用の実装。
    static final class OrderService {
        List<OrderResponse> findByStatus(String status) {
            return List.of(new OrderResponse(10L, status));
        }
        OrderResponse find(long id) {
            return new OrderResponse(id, "WAITING");
        }
        OrderResponse create(OrderController.OrderRequest request) {
            return new OrderResponse(11L, "WAITING");
        }
    }
}
