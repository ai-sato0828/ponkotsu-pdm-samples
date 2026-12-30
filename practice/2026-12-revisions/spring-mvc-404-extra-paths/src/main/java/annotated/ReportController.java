package annotated;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

// OK: SpringのControllerとして登録される
@Controller
public class ReportController {

    @GetMapping("/reports")
    public String list() {
        return "report/list";
    }
}
