import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StringBuilderEqualityTest {
    @Test
    void StringBuilderのequalsは内容比較しない() {
        StringBuilder a = new StringBuilder("Java");
        StringBuilder b = new StringBuilder("Java");

        assertNotEquals(a, b);
        assertEquals(a.toString(), b.toString());
    }

    @Test
    void StringのcontentEqualsで比較できる() {
        String expected = "Java";
        StringBuilder actual =
                new StringBuilder("Java");

        assertTrue(expected.contentEquals(actual));
    }

    @Test
    void 変更前の文字列は変わらない() {
        StringBuilder current = new StringBuilder("Java");
        StringBuilder alias = current;
        String snapshot = current.toString();

        current.append(" 17");

        assertSame(current, alias);
        assertEquals("Java 17", alias.toString());
        assertEquals("Java", snapshot);
        assertFalse(snapshot.contentEquals(current));
    }
}
