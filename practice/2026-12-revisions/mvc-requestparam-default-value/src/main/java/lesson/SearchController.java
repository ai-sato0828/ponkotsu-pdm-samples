package lesson;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@RestController
public class SearchController {
    @GetMapping("/api/employees")
    String required(@RequestParam("keyword") @NotBlank @Size(max = 50) String keyword,
                    @RequestParam(value = "page", defaultValue = "0") @Min(0) int page) {
        return keyword + ":" + page;
    }

    @GetMapping("/defaults/api/employees")
    String defaults(@RequestParam(value = "keyword", defaultValue = "ALL")
                    @NotBlank @Size(max = 50) String keyword,
                    @RequestParam(value = "page", defaultValue = "0") @Min(0) int page) {
        return keyword + ":" + page;
    }

    @GetMapping("/optional")
    String optional(@RequestParam(value = "keyword", required = false) String keyword) {
        return keyword == null ? "missing" : "given:" + keyword;
    }

    @GetMapping("/checked")
    String checked(@RequestParam(value = "keyword", required = false) @NotBlank String keyword) {
        return keyword;
    }

    @GetMapping("/valid-only")
    String validOnly(@RequestParam("keyword") @Valid String keyword) {
        return "given:" + keyword;
    }

    @GetMapping("/api/orders")
    String orders(@RequestParam("customerCode") @NotBlank String customerCode,
                  @RequestParam("limit") @Min(1) int limit) {
        return customerCode + ":" + limit;
    }

    // 誤った置き方を意図的に再現する。
    @GetMapping("/broken")
    String broken(@RequestParam("keyword") @NotBlank String keyword,
                  BindingResult bindingResult) {
        return "handler-called";
    }

    public record EmployeeSearchForm(@Size(max = 50) String keyword,
                                     String departmentCode,
                                     @Min(0) Integer page,
                                     @Min(1) @Max(100) Integer size) {}

    @GetMapping("/form")
    String form(@Valid @ModelAttribute EmployeeSearchForm form, BindingResult result) {
        return result.hasErrors() ? result.getFieldError().getField() : "OK";
    }

    public record OrderInput(@NotBlank String itemCode) {}

    @PostMapping("/dto-only")
    String json(@Valid @RequestBody OrderInput order) {
        return "accepted";
    }

    @PostMapping("/dto-and-query")
    String withChannel(@Valid @RequestBody OrderInput order,
                       @RequestParam("channel") @NotBlank String channel) {
        return "accepted";
    }
}
