package lab;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ReportHeading {
    private final String title;

    public ReportHeading(@Value("${report.branch}") String branch) {
        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("branch is required");
        }
        this.title = branch + " 月報";
    }

    public String title() {
        return title;
    }
}
