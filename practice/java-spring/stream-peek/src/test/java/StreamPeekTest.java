import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class StreamPeekTest {
    @Test
    void 終端操作がなければpeekは実行されない() {
        AtomicInteger calls = new AtomicInteger();

        Stream<String> stream = List.of("A", "B").stream()
                .peek(value -> calls.incrementAndGet());

        assertEquals(0, calls.get());
    }

    @Test
    void findFirstは必要な位置まで処理する() {
        AtomicInteger calls = new AtomicInteger();

        Optional<String> result = List.of("A", "B", "C").stream()
                .peek(value -> calls.incrementAndGet())
                .filter("B"::equals)
                .findFirst();

        assertEquals(Optional.of("B"), result);
        assertEquals(2, calls.get());
    }
}
