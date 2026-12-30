package example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dispatch_task")
public class DispatchTask {
    @Id
    private Long id;
    private String status;
    private String memo;

    protected DispatchTask() {}

    public DispatchTask(Long id, String status, String memo) {
        this.id = id;
        this.status = status;
        this.memo = memo;
    }

    public String status() {
        return status;
    }

    public String memo() {
        return memo;
    }

    public void changeMemo(String text) {
        memo = text;
    }
}
