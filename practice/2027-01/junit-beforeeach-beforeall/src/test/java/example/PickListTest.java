package example;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_METHOD)
class PickListTest {
    private static List<String> labels;
    private static int allCount;
    private static int eachCount;
    private int setupsOnThisInstance;
    private PickList work;

    @BeforeAll
    static void loadLabels() {
        allCount++;
        labels = List.of("A", "B", "C");
    }

    @BeforeEach
    void prepareWork() {
        eachCount++;
        setupsOnThisInstance++;
        work = new PickList(labels);
    }

    @ParameterizedTest
    @ValueSource(strings = {"A", "B", "C"})
    void pickOne(String label) {
        assertEquals(1, allCount);
        assertEquals(1, setupsOnThisInstance);
        assertEquals(List.of("A", "B", "C"), work.remaining());
        assertTrue(work.pick(label));
        assertEquals(2, work.remaining().size());
        assertFalse(work.pick(label));
        assertEquals(3, labels.size());
    }

    @AfterAll
    static void report() {
        System.out.printf("PER_METHOD all=%d each=%d%n", allCount, eachCount);
    }
}
