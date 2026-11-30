import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class GroupingByNullSample {

    record ImportedRow(String rowId, String departmentCode) {
    }

    static List<ImportedRow> inputRows() {
        return List.of(
                new ImportedRow("R01", "SALES"),
                new ImportedRow("R02", null),
                new ImportedRow("R03", "ENG"),
                new ImportedRow("R04", "SALES"),
                new ImportedRow("R05", "UNASSIGNED"),
                new ImportedRow("R06", null)
        );
    }

    static Map<String, Long> countByDepartment(List<ImportedRow> rows) {
        return rows.stream()
                .collect(Collectors.groupingBy(
                        ImportedRow::departmentCode,
                        Collectors.counting()));
    }

    static Map<String, Long> countByDepartmentWithHashMap(List<ImportedRow> rows) {
        return rows.stream()
                .collect(Collectors.groupingBy(
                        ImportedRow::departmentCode,
                        HashMap::new,
                        Collectors.counting()));
    }

    static Map<String, Long> countAssignedOnly(List<ImportedRow> rows) {
        return rows.stream()
                .filter(row -> row.departmentCode() != null)
                .collect(Collectors.groupingBy(
                        ImportedRow::departmentCode,
                        Collectors.counting()));
    }

    static Map<String, Long> countWithFallbackCode(List<ImportedRow> rows) {
        return rows.stream()
                .collect(Collectors.groupingBy(
                        row -> Optional.ofNullable(row.departmentCode())
                                .orElse("UNASSIGNED"),
                        Collectors.counting()));
    }

    static Map<Optional<String>, Long> countKeepingUnassigned(List<ImportedRow> rows) {
        return rows.stream()
                .collect(Collectors.groupingBy(
                        row -> Optional.ofNullable(row.departmentCode()),
                        Collectors.counting()));
    }

    public static void main(String[] args) {
        List<ImportedRow> rows = inputRows();
        System.out.println("入力: " + rows.size() + "件");

        showFailure("groupingBy", () -> countByDepartment(rows));
        showFailure("HashMap::new", () -> countByDepartmentWithHashMap(rows));

        Map<String, Long> assignedOnly = countAssignedOnly(rows);
        System.out.println("filter後の合計: " + totalCount(assignedOnly) + "件");
        Map<String, Long> fallbackCode = countWithFallbackCode(rows);
        System.out.println("固定文字列へ置換: UNASSIGNED=" + fallbackCode.get("UNASSIGNED"));

        Map<Optional<String>, Long> counts = countKeepingUnassigned(rows);
        System.out.println("SALES=" + counts.get(Optional.of("SALES")));
        System.out.println("ENG=" + counts.get(Optional.of("ENG")));
        System.out.println("UNASSIGNED=" + counts.get(Optional.of("UNASSIGNED")));
        System.out.println("未設定=" + counts.get(Optional.empty()));
        System.out.println("Optionalで集計後の合計: " + totalCount(counts) + "件");
    }

    private static void showFailure(String label, Runnable action) {
        try {
            action.run();
        } catch (NullPointerException e) {
            System.out.println(label + ": " + e);
        }
    }

    private static long totalCount(Map<?, Long> counts) {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }
}
