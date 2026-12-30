package lab;

import java.util.List;

import lab.store.OrderQueries;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class OrderController {
    private final OrderQueries queries;

    public OrderController(OrderQueries queries) {
        this.queries = queries;
    }

    @GetMapping("/orders")
    public List<Long> orders(@RequestParam("code") String selected) {
        return queries.orderIds(selected);
    }
}
