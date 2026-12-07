import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class CsvKeyCollision {
    public record InputRow(int lineNumber, String rawKey, String note) {}

    public record PreparedRow(int lineNumber, String key, String note) {}

    public static final class ImportRejectedException extends IllegalArgumentException {
        public final String reason;
        public final String key;
        public final Integer firstLine;
        public final int currentLine;

        private ImportRejectedException(String reason, String key,
                                        Integer firstLine, int currentLine) {
            super(reason + (key == null ? "" : " key=" + key)
                    + (firstLine == null ? "" : " firstLine=" + firstLine)
                    + " currentLine=" + currentLine);
            this.reason = reason;
            this.key = key;
            this.firstLine = firstLine;
            this.currentLine = currentLine;
        }
    }

    public static String normalizeKey(String rawKey) {
        if (rawKey == null) {
            return null;
        }
        int start = 0;
        int end = rawKey.length();
        while (start < end && isEdgePadding(rawKey.charAt(start))) {
            start++;
        }
        while (start < end && isEdgePadding(rawKey.charAt(end - 1))) {
            end--;
        }
        return rawKey.substring(start, end);
    }

    private static boolean isEdgePadding(char c) {
        return c == '\u0020' || c == '\u3000' || c == '\u00A0';
    }

    // 失敗例: 先に入った行が、後の行で上書きされる。
    public static Map<String, PreparedRow> indexWithOverwrite(List<InputRow> input) {
        Map<String, PreparedRow> byKey = new LinkedHashMap<>();
        for (InputRow row : input) {
            PreparedRow prepared = prepareRow(row);
            byKey.put(prepared.key(), prepared);
        }
        return byKey;
    }

    public static List<PreparedRow> prepareBatch(List<InputRow> input) {
        Map<String, PreparedRow> byKey = new LinkedHashMap<>();
        for (InputRow row : input) {
            PreparedRow prepared = prepareRow(row);
            PreparedRow first = byKey.putIfAbsent(prepared.key(), prepared);
            if (first != null) {
                throw new ImportRejectedException(
                        "DUPLICATE_KEY", prepared.key(), first.lineNumber(),
                        prepared.lineNumber());
            }
        }
        return List.copyOf(byKey.values());
    }

    private static PreparedRow prepareRow(InputRow row) {
        String key = normalizeKey(row.rawKey());
        if (key == null || key.isEmpty()) {
            throw new ImportRejectedException("EMPTY_KEY", null, null, row.lineNumber());
        }
        return new PreparedRow(row.lineNumber(), key, row.note());
    }

    public static void importAll(List<InputRow> input, Consumer<List<PreparedRow>> saveAll) {
        List<PreparedRow> ready = prepareBatch(input);
        saveAll.accept(ready);
    }
}
