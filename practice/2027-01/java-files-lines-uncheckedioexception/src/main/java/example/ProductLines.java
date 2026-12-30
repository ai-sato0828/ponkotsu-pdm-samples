package example;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

public final class ProductLines {
    // 比較用。返す段階で既に閉じているため、呼び出し元で読み込めない。
    public static Stream<String> closedTooSoon(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path)) {
            return lines;
        }
    }

    public static List<String> read(Path path, Charset charset) throws IOException {
        return readAndClose(Files.lines(path, charset));
    }

    static List<String> readAndClose(Stream<String> lines) throws IOException {
        try (lines) {
            return lines.toList();
        } catch (UncheckedIOException failure) {
            throw new IOException("商品一覧を読み取れませんでした", failure);
        }
    }
}
