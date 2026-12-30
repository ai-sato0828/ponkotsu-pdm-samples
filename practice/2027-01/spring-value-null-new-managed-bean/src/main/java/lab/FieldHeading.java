package lab;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FieldHeading {
    @Value("${report.branch}")
    private String branch;
    private final String initialTitle;

    public FieldHeading() {
        initialTitle = branch + " 月報";
    }

    public String branch() {
        return branch;
    }

    public String initialTitle() {
        return initialTitle;
    }

    public String currentTitle() {
        return branch + " 月報";
    }
}
