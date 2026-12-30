package info.syachiku.samples;

import java.util.List;
import java.util.Map;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TaskController {
    private static final Map<String, String> COLUMNS =
            Map.of("deadline", "dueDate", "priority", "priority");
    private final Tasks tasks;

    public TaskController(Tasks tasks) { this.tasks = tasks; }

    @GetMapping("/tasks")
    public List<Long> list(Pageable request) {
        Sort mapped = Sort.unsorted();
        for (Sort.Order order : request.getSort()) {
            String column = COLUMNS.get(order.getProperty());
            if (column == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unknown sort key: " + order.getProperty());
            }
            mapped = mapped.and(Sort.by(order.getDirection(), column));
        }
        Sort stable = mapped.and(Sort.by("id").ascending());
        PageRequest page = PageRequest.of(request.getPageNumber(),
                request.getPageSize(), stable);
        return tasks.findAll(page).map(WorkItem::getId).getContent();
    }
}
