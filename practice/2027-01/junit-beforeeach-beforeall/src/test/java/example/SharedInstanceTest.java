package example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SharedInstanceTest {
    private int allCount;
    private int eachCount;
    private List<String> labels;
    private PickList work;

    @BeforeAll
    void loadLabels() {
        allCount++;
        labels = List.of("A", "B", "C");
    }

    @BeforeEach
    void prepareWork() {
        eachCount++;
        work = new PickList(labels);
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "B", "C"})
    void pickOne(String label) {
        assertEquals(1, allCount);
        assertEquals(3, work.remaining().size());
        assertTrue(work.pick(label));
        assertEquals(2, work.remaining().size());
    }

    @Test
    void assigningTheSameListDoesNotResetIt() {
        PickList first = work;
        assertTrue(first.pick("A"));
        PickList second = work;
        assertSame(first, second);
        assertEquals(List.of("B", "C"), second.remaining());
        assertEquals(List.of("A", "B", "C"), new PickList(labels).remaining());
    }

    @AfterAll
    void report() {
        System.out.printf("PER_CLASS all=%d each=%d%n", allCount, eachCount);
    }
}
