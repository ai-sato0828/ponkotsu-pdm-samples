import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

final class TemporaryDirectory implements AutoCloseable {
    private final Path path;

    TemporaryDirectory(Path parent) throws IOException {
        this.path = Files.createTempDirectory(parent, "practice-");
    }

    Path path() {
        return path;
    }

    @Override
    public void close() throws IOException {
        Files.deleteIfExists(path);
    }
}
