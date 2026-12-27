import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SplitColumnsTest {
    @Test
    void カンマ区切りの文字列を順番どおり分割する() {
        String[] actual = "A,B,C".split(",", -1);

        assertArrayEquals(
                new String[]{"A", "B", "C"},
                actual);
    }

    @Test
    void 最後の列が空でも列数を守る() {
        String[] actual = "A,B,".split(",", -1);
        assertArrayEquals(new String[]{"A", "B", ""}, actual);
    }
}
