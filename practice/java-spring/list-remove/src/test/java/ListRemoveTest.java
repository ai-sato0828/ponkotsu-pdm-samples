import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class ListRemoveTest {
    @Test
    void 値1だけを削除する() {
        List<Integer> ids =
                new ArrayList<>(List.of(1, 2, 3));

        boolean removed =
                ids.remove(Integer.valueOf(1));

        assertTrue(removed);
        assertEquals(List.of(2, 3), ids);
    }

    @Test
    void 存在しない値ならfalseを返す() {
        List<Integer> ids =
                new ArrayList<>(List.of(1, 2, 3));

        assertFalse(ids.remove(Integer.valueOf(9)));
        assertEquals(List.of(1, 2, 3), ids);
    }

    @Test
    void 範囲外の添字は例外になる() {
        List<Integer> ids =
                new ArrayList<>(List.of(1));

        assertThrows(
                IndexOutOfBoundsException.class,
                () -> ids.remove(1));
    }

    @Test
    void 添字1なら値2が消える() {
        List<Integer> ids = new ArrayList<>(List.of(1, 2, 3));
        Integer removed = ids.remove(1);
        assertEquals(Integer.valueOf(2), removed);
        assertEquals(List.of(1, 3), ids);
    }
}
