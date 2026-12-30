import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.util.Arrays;

class ImportServiceTest {
    private final ImportService service = new ImportService();

    @Test
    void plainDigits() {
        assertEquals(1200, service.importRow("1200"));
    }

    @Test
    void fromImportToCause() {
        var failure = assertThrows(IllegalStateException.class, () -> service.importRow("1,200"));
        assertEquals("注文CSVの取込に失敗しました", failure.getMessage());
        var cause = assertInstanceOf(NumberFormatException.class, failure.getCause());
        assertTrue(cause.getMessage().contains("1,200"));
        assertEquals("importRow", failure.getStackTrace()[0].getMethodName());
        var frames = Arrays.stream(cause.getStackTrace())
                .filter(f -> f.getClassName().equals("ImportService")).toList();
        assertEquals("parseAmount", frames.get(0).getMethodName());
        assertEquals("importRow", frames.get(1).getMethodName());
    }

    @Test
    void alternativeWrapper() {
        var failure = assertThrows(IllegalStateException.class, () -> service.convertWithContext("1,200"));
        assertEquals("注文金額の変換に失敗しました", failure.getMessage());
        assertInstanceOf(NumberFormatException.class, failure.getCause());
    }
}
