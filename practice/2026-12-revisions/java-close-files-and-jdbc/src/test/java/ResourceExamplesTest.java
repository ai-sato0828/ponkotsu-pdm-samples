import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class ResourceExamplesTest {
    @TempDir Path home;
    private final ResourceExamples example = new ResourceExamples();

    private Path input() throws IOException {
        return Files.write(home.resolve("input.txt"), List.of("1行目", "2行目"));
    }

    @Test
    void readTwoLines() throws Exception {
        assertEquals(List.of("1行目", "2行目"), example.byReader(input()));
    }

    @Test
    void manualFinallyReadsFirstLine() throws Exception {
        assertEquals("1行目", example.manual(input()));
    }

    @Test
    void writerFlushesOnClose() throws Exception {
        Path f = home.resolve("output.txt");
        example.write(f);
        assertEquals("hello", Files.readString(f));
    }

    @Test
    void existingVariableReadsFirstLine() throws Exception {
        assertEquals("1行目", example.existingVariable(input()));
    }

    @Test
    void listUsableAfterReturn() throws Exception {
        var result = example.readAll(input());
        assertEquals(List.of("1行目", "2行目"), result);
    }

    @Test
    void closedStreamCannotBeRead() throws Exception {
        var result = example.wrong(input());
        assertThrows(IllegalStateException.class, result::toList);
    }

    @Test
    void emptyDirectory() throws Exception {
        Path local;
        try (var dir = new TemporaryDirectory(home)) {
            local = dir.path();
            assertTrue(Files.isDirectory(local));
        }
        assertFalse(Files.exists(local));
    }

    @Test
    void directoryWithAFileIsKept() throws Exception {
        var dir = new TemporaryDirectory(home);
        Files.writeString(dir.path().resolve("sample.txt"), "hello");
        assertThrows(DirectoryNotEmptyException.class, dir::close);
        assertTrue(Files.exists(dir.path().resolve("sample.txt")));
    }

    @Test
    void copyValueBeforeClosingConnection() throws Exception {
        var ds = new JdbcDataSource();
        ds.setURL("jdbc:h2:mem:" + UUID.randomUUID());
        try (var keeper = ds.getConnection(); var statement = keeper.createStatement()) {
            statement.execute("create table records(user_id varchar primary key, label varchar not null)");
            statement.execute("insert into records values ('A', 'ノート')");
            var repository = new JdbcLookup();
            assertEquals(Optional.of("ノート"), repository.lookup(ds, "A"));
            assertEquals(Optional.empty(), repository.lookup(ds, "B"));
        }
    }
}
