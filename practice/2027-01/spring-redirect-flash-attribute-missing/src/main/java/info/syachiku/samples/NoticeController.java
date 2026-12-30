package info.syachiku.samples;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class NoticeController {
    @PostMapping("/plain")
    public String plain(Model model, RedirectAttributes redirect) {
        model.addAttribute("notice", "saved");
        return "redirect:/orders/42";
    }

    @PostMapping("/query")
    public String query(RedirectAttributes redirect) {
        redirect.addAttribute("notice", "saved");
        return "redirect:/orders/42";
    }

    @PostMapping("/flash")
    public String flash(RedirectAttributes redirect) {
        redirect.addFlashAttribute("notice", "saved");
        return "redirect:/orders/42";
    }

    @GetMapping("/orders/{id}")
    @ResponseBody
    public String show(Model model) {
        return model.containsAttribute("notice")
                ? (String) model.getAttribute("notice") : "none";
    }
}
