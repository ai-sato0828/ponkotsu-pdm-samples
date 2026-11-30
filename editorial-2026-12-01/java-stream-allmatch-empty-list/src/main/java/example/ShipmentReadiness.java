package example;

import java.util.List;

public class ShipmentReadiness {
    public record Line(String sku, boolean allocated) {}

    public enum Result {
        NO_LINES, UNALLOCATED, READY
    }

    public boolean canShipBefore(List<Line> lines) {
        return lines.stream().allMatch(Line::allocated);
    }

    public Result check(List<Line> lines) {
        if (lines.isEmpty()) {
            return Result.NO_LINES;
        }
        return lines.stream().allMatch(Line::allocated)
                ? Result.READY
                : Result.UNALLOCATED;
    }
}
