import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public final class StrictUtf8Sample {
    static String readUtf8(byte[] content) throws CharacterCodingException {
        return StandardCharsets.UTF_8.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT)
                .decode(ByteBuffer.wrap(content))
                .toString();
    }

    public static void main(String[] args) throws CharacterCodingException {
        byte[] broken = {'A', '1', (byte) 0xC3, 0x28, ',', '2'};
        byte[] ordinary = "A101,備考".getBytes(StandardCharsets.UTF_8);
        byte[] literalReplacement = "A102,�".getBytes(StandardCharsets.UTF_8);
        byte[] incomplete = {'A', (byte) 0xE3, (byte) 0x81};

        String substituted = new String(broken, StandardCharsets.UTF_8);
        equal("A1�(,2", substituted);
        equal("A101,備考", readUtf8(ordinary));
        equal("A102,�", readUtf8(literalReplacement));
        equal("MalformedInputException", malformedType(broken));
        equal("MalformedInputException", malformedType(incomplete));

        System.out.println("置換あり: " + substituted);
        System.out.println("REPORTの結果: " + malformedType(broken));
        System.out.println("正常な日本語: " + readUtf8(ordinary));
        System.out.println("最初からU+FFFDを含む入力: " + readUtf8(literalReplacement));
        System.out.println("5項目を確認");
    }

    private static String malformedType(byte[] bytes) throws CharacterCodingException {
        try {
            readUtf8(bytes);
        } catch (MalformedInputException expected) {
            return expected.getClass().getSimpleName();
        }
        throw new AssertionError("不正なバイトが受理された");
    }

    private static void equal(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected=" + expected + ", actual=" + actual);
        }
    }
}
