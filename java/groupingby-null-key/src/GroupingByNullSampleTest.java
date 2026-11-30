import java.util.List;
import java.util.Map;
import java.util.Optional;

public class GroupingByNullSampleTest {

    public static void main(String[] args) {
        List<GroupingByNullSample.ImportedRow> rows = GroupingByNullSample.inputRows();

        expectNullPointer("groupingBy", () -> GroupingByNullSample.countByDepartment(rows));
        expectNullPointer("HashMap指定", () -> GroupingByNullSample.countByDepartmentWithHashMap(rows));

        Map<String, Long> assignedOnly = GroupingByNullSample.countAssignedOnly(rows);
        expectEquals(
                "filterでは未設定2件が集計から落ちる",
                Map.of("SALES", 2L, "ENG", 1L, "UNASSIGNED", 1L),
                assignedOnly);

        Map<String, Long> fallbackCode = GroupingByNullSample.countWithFallbackCode(rows);
        expectEquals("固定文字列は実部門1件と未設定2件を混同する", 3L, fallbackCode.get("UNASSIGNED"));

        Map<Optional<String>, Long> counts = GroupingByNullSample.countKeepingUnassigned(rows);
        expectEquals(
                "Optionalキーは実部門と未設定を別々に数える",
                Map.of(
                        Optional.of("SALES"), 2L,
                        Optional.of("ENG"), 1L,
                        Optional.of("UNASSIGNED"), 1L,
                        Optional.<String>empty(), 2L),
                counts);
        expectEquals(
                "入力件数と集計の合計が一致する",
                (long) rows.size(),
                counts.values().stream().mapToLong(Long::longValue).sum());

        System.out.println("6件の検証が通りました。");
    }

    private static void expectNullPointer(String label, Runnable action) {
        try {
            action.run();
        } catch (NullPointerException e) {
            expectEquals(label + "の例外メッセージ", "element cannot be mapped to a null key", e.getMessage());
            return;
        }
        throw new AssertionError(label + "でNullPointerExceptionが発生しませんでした。");
    }

    private static void expectEquals(String label, Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(label + ": 期待値=" + expected + ", 実際=" + actual);
        }
    }
}
