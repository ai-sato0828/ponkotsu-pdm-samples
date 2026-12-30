package info.syachiku.samples;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

@Entity
public class WorkItem {
    @Id private Long id;
    private LocalDate dueDate;
    private int priority;

    protected WorkItem() {}

    WorkItem(long id, LocalDate dueDate, int priority) {
        this.id = id;
        this.dueDate = dueDate;
        this.priority = priority;
    }

    public Long getId() { return id; }
}
