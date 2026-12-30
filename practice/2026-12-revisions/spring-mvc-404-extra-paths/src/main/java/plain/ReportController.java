package plain;

import org.springframework.web.bind.annotation.GetMapping;

// NG: 普通のJavaクラスなのでSpring MVCへ登録されない
public class ReportController {

    @GetMapping("/reports")
    public String list() {
        return "report/list";
    }
}
