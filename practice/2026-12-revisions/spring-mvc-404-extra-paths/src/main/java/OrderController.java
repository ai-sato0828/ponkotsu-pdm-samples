import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin/orders")
public class OrderController {
    private final OrderService orderService = new OrderService();

    @GetMapping("/detail/{orderId}")
    public String detail(
            @PathVariable("orderId") Long orderId,
            Model model) {
        model.addAttribute("order", orderService.find(orderId));
        return "order/detail";
    }
}
