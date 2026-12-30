package example;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.charset.MalformedInputException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class ProductLinesTest {
    private static final Charset SJIS = Charset.forName("Shift_JIS");
    @TempDir Path directory;

    private Path fixture() throws IOException {
        return Files.writeString(directory.resolve("items.txt"), "A1\nあ\n", SJIS);
    }

    @Test
    void openFailsForMissingFile() {
        Path missing = directory.resolve("missing.txt");
        assertThrows(NoSuchFileException.class, () -> ProductLines.read(missing, UTF_8));
    }

    @Test
    void decodingFailsOnlyWhenTheStreamIsRead() throws IOException {
        Path path = fixture();
        assertArrayEquals(new byte[]{65, 49, 10, (byte) 0x82, (byte) 0xA0, 10},
                Files.readAllBytes(path));
        try (Stream<String> lines = assertDoesNotThrow(() -> Files.lines(path))) {
            UncheckedIOException failure = assertThrows(UncheckedIOException.class, lines::toList);
            assertInstanceOf(MalformedInputException.class, failure.getCause());
        }
    }

    @Test
    void terminalOperationDoesNotCallClose() throws IOException {
        AtomicBoolean closed = new AtomicBoolean();
        try (Stream<String> lines = Files.lines(fixture(), SJIS).onClose(() -> closed.set(true))) {
            assertEquals(List.of("A1", "あ"), lines.toList());
            assertFalse(closed.get());
        }
        assertTrue(closed.get());
    }

    @Test
    void readClosesOnFailureAndPreservesCause() throws IOException {
        AtomicBoolean closed = new AtomicBoolean();
        Stream<String> lines = Files.lines(fixture(), UTF_8).onClose(() -> closed.set(true));
        IOException failure = assertThrows(IOException.class, () -> ProductLines.readAndClose(lines));
        assertTrue(closed.get());
        assertEquals("商品一覧を読み取れませんでした", failure.getMessage());
        UncheckedIOException cause = assertInstanceOf(UncheckedIOException.class, failure.getCause());
        assertInstanceOf(MalformedInputException.class, cause.getCause());
    }

    @Test
    void returnLinesAfterReadingRatherThanAClosedStream() throws IOException {
        Path path = Files.writeString(directory.resolve("utf8.txt"), "A1\nあ\n", UTF_8);
        Stream<String> closed = ProductLines.closedTooSoon(path);
        assertThrows(IllegalStateException.class, closed::toList);
        assertEquals(List.of("A1", "あ"), ProductLines.read(path, UTF_8));
        assertEquals(List.of("A1", "あ"), ProductLines.read(fixture(), SJIS));
    }
}
