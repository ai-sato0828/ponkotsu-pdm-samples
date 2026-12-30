import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class EqualityTest {
    @Test
    void noteAffectsEqualityButIsNotPrinted() {
        var a = new LombokToStringExample.ChildWithParent("u-7", "A", "operator");
        var b = new LombokToStringExample.ChildWithParent("u-7", "B", "operator");
        assertEquals(a.toString(), b.toString());
        assertNotEquals(a, b);
        assertFalse(a.toString().contains("privateNote"));
    }

    @Test
    void parentIdMatters() {
        var a = new LombokToStringExample.ChildWithParent("u-7", "A", "operator");
        var b = new LombokToStringExample.ChildWithParent("u-8", "A", "operator");
        assertNotEquals(a.toString(), b.toString());
        assertNotEquals(a, b);
    }

    @Test
    void roleMatters() {
        var a = new LombokToStringExample.ChildWithParent("u-7", "A", "operator");
        var b = new LombokToStringExample.ChildWithParent("u-7", "A", "reader");
        assertNotEquals(a.toString(), b.toString());
        assertNotEquals(a, b);
    }

    @Test
    void sameValues() {
        var a = new LombokToStringExample.ChildWithParent("u-7", "A", "operator");
        var b = new LombokToStringExample.ChildWithParent("u-7", "A", "operator");
        assertEquals(a.toString(), b.toString());
        assertEquals(a, b);
    }
}
