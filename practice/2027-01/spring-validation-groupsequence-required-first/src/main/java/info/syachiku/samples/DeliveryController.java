package info.syachiku.samples;

import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import static info.syachiku.samples.DeliveryForm.*;

@RestController
public class DeliveryController {
    @PostMapping("/all")
    public String all(@Validated({Required.class, Format.class})
                      @ModelAttribute DeliveryForm form, BindingResult result) {
        return report(result);
    }

    @PostMapping("/ordered")
    public String ordered(@Validated(InOrder.class)
                          @ModelAttribute DeliveryForm form, BindingResult result) {
        return report(result);
    }

    private String report(BindingResult result) {
        return result.getFieldErrors().stream()
                .map(error -> error.getField() + "/" + error.getCode())
                .sorted().toList().toString();
    }
}
