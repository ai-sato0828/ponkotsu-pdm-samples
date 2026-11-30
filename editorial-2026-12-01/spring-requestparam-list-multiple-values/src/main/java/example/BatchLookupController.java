package example;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BatchLookupController {
    @GetMapping("/before/orders")
    public List<Long> single(@RequestParam("id") Long id) {
        return List.of(id);
    }

    @GetMapping("/orders")
    public List<Long> multiple(@RequestParam("id") List<Long> ids) {
        return ids;
    }
}
