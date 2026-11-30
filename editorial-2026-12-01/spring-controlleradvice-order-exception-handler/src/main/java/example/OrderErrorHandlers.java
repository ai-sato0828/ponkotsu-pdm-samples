package example;

import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

public class OrderErrorHandlers {
    public static final class OrderNotFound extends RuntimeException {}

    @RestController
    public static class Orders {
        @GetMapping("/orders/missing")
        public void missing() {
            throw new OrderNotFound();
        }

        @GetMapping("/orders/failure")
        public void failed() {
            throw new IllegalStateException("Synthetic storage failure");
        }
    }

    @RestControllerAdvice
    @Order(10)
    public static class MissingOrderAdvice {
        @ExceptionHandler(OrderNotFound.class)
        public ResponseEntity<Map<String, String>> handle() {
            return ResponseEntity.status(404).body(Map.of("code", "ORDER_NOT_FOUND"));
        }
    }

    @RestControllerAdvice
    public static class FallbackAdvice implements Ordered {
        private final int order;

        public FallbackAdvice(int order) {
            this.order = order;
        }

        @Override
        public int getOrder() {
            return order;
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<Map<String, String>> handle() {
            return ResponseEntity.status(500).body(Map.of("code", "UNEXPECTED_ERROR"));
        }
    }
}
