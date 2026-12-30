package example;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static example.ShipmentCsv.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class ShipmentCsvTest {
    private final Shipment first = new Shipment("001", "箱,大", "受付で\"確認\"\r\n午後便");
    private final Shipment second = new Shipment("002", "封筒", "");
    private final List<Shipment> rows = List.of(first, second);

    private List<CSVRecord> parse(String text) throws IOException {
        try (CSVParser parser = CSVParser.parse(text, CSVFormat.RFC4180)) {
            return parser.getRecords();
        }
    }

    @Test
    void joiningByCommaAddsAnUnwantedColumn() throws IOException {
        Shipment row = new Shipment("001", "箱,大", "通常便");
        CSVRecord parsed = parse(joinRow(row)).get(0);
        assertEquals(4, parsed.size());
        assertEquals("大", parsed.get(2));
        assertEquals("通常便", parsed.get(3));
    }

    @Test
    void exportMatchesAgreedBytesIncludingTheLastEmptyCell() throws IOException {
        String expected = "id,item,memo\r\n"
                + "001,\"箱,大\",\"受付で\"\"確認\"\"\r\n午後便\"\r\n"
                + "002,封筒,\r\n";
        assertArrayEquals(expected.getBytes(UTF_8), export(rows));
    }

    @Test
    void exportedFileRestoresEachField(@TempDir Path dir) throws IOException {
        Path path = Files.write(dir.resolve("shipments.csv"), export(rows));
        String text = Files.readString(path, UTF_8);
        assertEquals(4, text.lines().count());
        List<CSVRecord> records = parse(text);
        assertEquals(3, records.size());
        assertEquals(List.of("id", "item", "memo"), records.get(0).toList());
        for (int i = 0; i < rows.size(); i++) {
            CSVRecord record = records.get(i + 1);
            Shipment original = rows.get(i);
            assertEquals(3, record.size());
            assertEquals(original.id(), record.get(0));
            assertEquals(original.item(), record.get(1));
            assertEquals(original.memo(), record.get(2));
        }
    }

    @Test
    void zeroShipmentsStillWriteAHeader() throws IOException {
        assertEquals("id,item,memo\r\n", new String(export(List.of()), UTF_8));
    }

    @Test
    void nullMemoIsNotSilentlyTurnedIntoAnEmptyCell() {
        NullPointerException error = assertThrows(NullPointerException.class,
                () -> new Shipment("003", "袋", null));
        assertEquals("memo", error.getMessage());
    }
}
