package lab;

import org.springframework.stereotype.Service;

@Service
public class MonthlyReport {
    private final ReportHeading heading;

    public MonthlyReport(ReportHeading heading) {
        this.heading = heading;
    }

    public String firstLine() {
        return heading.title();
    }
}
