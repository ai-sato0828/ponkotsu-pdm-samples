import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class CsvKeyCollisionTest {
    private static int testCount;

    public static void main(String[] args) {
        var colliding = List.of(
                row(2, "A001", "先の行"),
                row(3, "\u3000A001\u00A0", "後の行"));
        run("Map.putの失敗例は後の行だけが残る", () -> {
            Map<String, CsvKeyCollision.PreparedRow> index =
                    CsvKeyCollision.indexWithOverwrite(colliding);
            equal(1, index.size());
            equal(3, index.get("A001").lineNumber());
            equal("後の行", index.get("A001").note());
            System.out.println("  map.put inputRows=2 remainingRows=1 key=A001 keptLine=3");
        });
        run("全角とNBSPの端空白で衝突したら両方の行を示して保存0回", () -> {
            var writes = new ArrayList<List<CsvKeyCollision.PreparedRow>>();
            var error = reject(colliding, writes);
            equal("DUPLICATE_KEY", error.reason);
            equal("A001", error.key);
            equal(2, error.firstLine);
            equal(3, error.currentLine);
            equal(0, writes.size());
            System.out.println("  " + error.getMessage() + " saves=" + writes.size());
        });
        run("完全一致の重複も拒否", () -> {
            var writes = new ArrayList<List<CsvKeyCollision.PreparedRow>>();
            var error = reject(List.of(row(4, "B002", ""), row(7, "B002", "")), writes);
            equal("DUPLICATE_KEY", error.reason);
            equal(4, error.firstLine);
            equal(7, error.currentLine);
            equal(0, writes.size());
        });
        run("半角・全角・NBSPが混在しても端だけ削る", () -> {
            equal("A001", CsvKeyCollision.normalizeKey(" \u3000\u00A0A001\u00A0\u3000 "));
            equal("A001", CsvKeyCollision.normalizeKey(" A001 "));
            equal("A001", CsvKeyCollision.normalizeKey("A001"));
        });
        run("nullキーは拒否して保存0回", () -> emptyKey(null));
        run("空文字キーは拒否して保存0回", () -> emptyKey(""));
        run("許可した端空白だけのキーは空になるので保存0回", () -> emptyKey(" \u3000\u00A0"));
        run("文字の内部幅が違うキーは別として保存1回", () -> {
            var writes = new ArrayList<List<CsvKeyCollision.PreparedRow>>();
            CsvKeyCollision.importAll(List.of(
                    row(2, "A001", ""),
                    row(3, "\uFF21001", ""),
                    row(4, "A 001", ""),
                    row(5, "A\u3000001", ""),
                    row(6, "A\u00A0001", "")), writes::add);
            equal(1, writes.size());
            equal(List.of("A001", "\uFF21001", "A 001", "A\u3000001", "A\u00A0001"),
                    writes.get(0).stream().map(CsvKeyCollision.PreparedRow::key).toList());
        });
        run("端のタブや先頭のBOMとゼロ幅スペースはこの契約では削らない", () -> {
            equal("\tA001\t", CsvKeyCollision.normalizeKey("\tA001\t"));
            equal("\uFEFFA001", CsvKeyCollision.normalizeKey("\uFEFFA001"));
            equal("\u200BA001", CsvKeyCollision.normalizeKey("\u200BA001"));
        });
        run("備考はそのまま、正常入力は元の行順で一括保存1回", () -> {
            var writes = new ArrayList<List<CsvKeyCollision.PreparedRow>>();
            String note = "\u3000要確認\u00A0 ";
            CsvKeyCollision.importAll(List.of(
                    row(2, " A001 ", note), row(3, "\u3000B002\u00A0", "そのまま")),
                    writes::add);
            equal(1, writes.size());
            equal(List.of(
                    new CsvKeyCollision.PreparedRow(2, "A001", note),
                    new CsvKeyCollision.PreparedRow(3, "B002", "そのまま")), writes.get(0));
            System.out.println("  valid inputRows=2 savedRows=2 saves=" + writes.size()
                    + " keys=[A001, B002] noteUnchanged=true");
        });
        System.out.println("PASS: " + testCount + " cases / Java " + System.getProperty("java.version"));
    }

    private static CsvKeyCollision.InputRow row(int line, String key, String note) {
        return new CsvKeyCollision.InputRow(line, key, note);
    }

    private static void emptyKey(String rawKey) {
        var writes = new ArrayList<List<CsvKeyCollision.PreparedRow>>();
        var error = reject(List.of(row(8, "A001", ""), row(9, rawKey, "")), writes);
        equal("EMPTY_KEY", error.reason);
        equal(9, error.currentLine);
        equal(null, error.firstLine);
        equal(0, writes.size());
    }

    private static CsvKeyCollision.ImportRejectedException reject(
            List<CsvKeyCollision.InputRow> rows,
            List<List<CsvKeyCollision.PreparedRow>> writes) {
        try {
            CsvKeyCollision.importAll(rows, writes::add);
            throw new AssertionError("重複または空キーを拒否する予定でした");
        } catch (CsvKeyCollision.ImportRejectedException e) {
            return e;
        }
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }

    private static void run(String name, Runnable test) {
        test.run();
        testCount++;
        System.out.println("OK " + name);
    }
}
