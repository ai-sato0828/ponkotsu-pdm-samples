package example;

import java.util.List;
import java.util.Objects;
import org.springframework.http.HttpStatus;
import org.springframework.util.MultiValueMap;
import org.springframework.web.server.ResponseStatusException;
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

    @GetMapping("/checked/orders")
    public List<Long> checked(@RequestParam("id") List<Long> ids,
                              @RequestParam MultiValueMap<String, String> raw) {
        // このAPIでは同じ名前のidを繰り返し、少なくとも1件送る。
        if (raw.keySet().stream().anyMatch(key -> key.startsWith("id["))
                || raw.getOrDefault("id", List.of()).stream().anyMatch(v -> v.contains(","))
                || ids.isEmpty() || ids.stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return ids;
    }
}
