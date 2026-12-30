import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;

public final class ResourceExamples {
    List<String> byReader(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            return reader.lines().toList();
        }
    }

    String manual(Path path) throws IOException {
        BufferedReader reader = null;
        try {
            reader = Files.newBufferedReader(path);
            return reader.readLine();
        } finally {
            if (reader != null) {
                reader.close();
            }
        }
    }

    void write(Path path) throws IOException {
        try (OutputStream output = Files.newOutputStream(path);
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(output, StandardCharsets.UTF_8))) {
            writer.write("hello");
        }
    }

    String existingVariable(Path path) throws IOException {
        BufferedReader reader = Files.newBufferedReader(path);
        try (reader) {
            return reader.readLine();
        }
    }

    List<String> readAll(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path)) {
            return lines.toList();
        }
    }

    Stream<String> wrong(Path path) throws IOException {
        try (Stream<String> lines = Files.lines(path)) {
            return lines;
        }
    }
}
