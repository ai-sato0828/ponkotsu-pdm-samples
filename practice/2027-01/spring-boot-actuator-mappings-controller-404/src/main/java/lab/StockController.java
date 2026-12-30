package lab;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class StockController {
    @GetMapping("/stock/{code}")
    public String quantity(@PathVariable("code") String code) {
        return code + "=7";
    }
}
