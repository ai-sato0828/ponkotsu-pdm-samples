import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Objects;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.io.ByteOrderMark;
import org.apache.commons.io.input.BOMInputStream;

public final class Utf8BomHeaderSample {
    private static final CSVFormat FORMAT = CSVFormat.RFC4180.builder()
            .setHeader().setSkipHeaderRecord(true).get();

    record ImportResult(List<String> header, List<String> ids, String firstMemo) {}

    static ImportResult importCsv(byte[] bytes, boolean removeBom) throws IOException {
        try (var input = new ByteArrayInputStream(bytes);
             Reader reader = new InputStreamReader(
                     removeBom ? BOMInputStream.builder()
                             .setInputStream(input)
                             .setByteOrderMarks(ByteOrderMark.UTF_8)
                             .setInclude(false)
                             .get() : input,
                     StandardCharsets.UTF_8);
             var parser = FORMAT.parse(reader)) {
            var header = parser.getHeaderNames();
            var ids = new ArrayList<String>();
            String firstMemo = null;
            for (var row : parser.getRecords()) {
                if (ids.isEmpty()) {
                    firstMemo = row.get("memo");
                }
                ids.add(row.isMapped("order_id") ? row.get("order_id") : "(missing)");
            }
            return new ImportResult(header, ids, firstMemo);
        }
    }

    public static void main(String[] args) throws IOException {
        String csv = "order_id,memo\r\nA101,本文\uFEFFは残す\r\n";
        byte[] withBom = ("\uFEFF" + csv).getBytes(StandardCharsets.UTF_8);
        byte[] withoutBom = csv.getBytes(StandardCharsets.UTF_8);

        ImportResult before = importCsv(withBom, false);
        ImportResult after = importCsv(withBom, true);
        ImportResult normal = importCsv(withoutBom, true);

        equal("efbbbf", HexFormat.of().formatHex(withBom, 0, 3));
        equal("\uFEFForder_id", before.header().get(0));
        equal(List.of("(missing)"), before.ids());
        equal(List.of("order_id", "memo"), after.header());
        equal(List.of("A101"), after.ids());
        equal("本文\uFEFFは残す", after.firstMemo());
        equal(after, normal);

        System.out.println("先頭3バイト: " + HexFormat.of().formatHex(withBom, 0, 3));
        System.out.printf("修正前のヘッダー先頭: U+%04X%n", before.header().get(0).codePointAt(0));
        System.out.println("修正前の注文ID: " + before.ids());
        System.out.println("修正後のヘッダー: " + after.header());
        System.out.println("修正後の注文ID: " + after.ids());
        System.out.println("7項目を確認");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
