import jakarta.validation.Validation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;
import org.junit.jupiter.api.Test;
import org.springframework.util.StringUtils;

import static org.junit.jupiter.api.Assertions.*;

class BlankExamplesTest {
    @Test
    void 空文字と半角全角の空白を比べる() {
        System.out.println("".isEmpty());   // true
        System.out.println(" ".isEmpty());  // false
        System.out.println("　".isEmpty()); // false
        System.out.println("A".isEmpty());  // false
        assertTrue("".isEmpty());
        assertFalse(" ".isEmpty());
        assertFalse("　".isEmpty());
        assertFalse("A".isEmpty());
    }

    @Test
    void 半角空白やタブだけの入力を判定する() {
        System.out.println("".isBlank());    // true
        System.out.println("   ".isBlank()); // true
        System.out.println("\t".isBlank());  // true
        System.out.println("A ".isBlank());  // false
        assertTrue("".isBlank());
        assertTrue("   ".isBlank());
        assertTrue("\t".isBlank());
        assertFalse("A ".isBlank());
    }

    private boolean broken(String value) {
        return value.isBlank() || value == null;
    }

    @Test
    void 左側を評価できないと右側のnull判定には届かない() {
        assertThrows(NullPointerException.class, () -> broken(null));
        assertTrue(BlankStringDemo.isMissing(null));
    }

    @Test
    @SuppressWarnings("deprecation")
    void Springの長さと文字の有無を区別する() {
        String value = " ";
        boolean oldEmpty = StringUtils.isEmpty(value);
        boolean noLength = !StringUtils.hasLength(value);
        boolean noText = !StringUtils.hasText(value);
        assertFalse(oldEmpty);
        assertFalse(noLength);
        assertTrue(noText);
    }

    @Test
    void stripの戻り値を使わないと元の空白は残る() {
        String input = "  ABC  ";
        input.strip();
        System.out.println(input); // 空白は残る

        String normalized = input.strip();
        System.out.println(normalized); // ABC
        assertEquals("  ABC  ", input);
        assertEquals("ABC", normalized);
    }

    private boolean missingIncludingNbsp(String value) {
        boolean missing = value == null
            || value.codePoints().allMatch(cp ->
                Character.isWhitespace(cp) || cp == 0x00A0);
        return missing;
    }

    @Test
    void 改行しない空白も未入力に含める場合() {
        String[] samples = {" \u00A0", "\u3000", "A\u00A0"};
        for (String value : samples) {
            value.codePoints().forEach(cp ->
                System.out.printf("U+%04X ", cp));
            System.out.println("isBlank=" + value.isBlank());
        }
        assertFalse(samples[0].isBlank());
        assertTrue(missingIncludingNbsp(samples[0]));
        assertTrue(missingIncludingNbsp(samples[1]));
        assertFalse(missingIncludingNbsp(samples[2]));
    }

    class UserForm {
        @NotBlank(message = "氏名を入力してください")
        private String name;

        @NotEmpty(message = "権限を1つ以上選択してください")
        private List<String> roles;
    }

    @Test
    void 氏名の空白と空の権限一覧を両方検出する() {
        try (var factory = Validation.byDefaultProvider().configure()
                .messageInterpolator(new ParameterMessageInterpolator()).buildValidatorFactory()) {
            var form = new UserForm();
            form.name = "   ";
            form.roles = List.of();
            var validator = factory.getValidator();
            assertEquals(2, validator.validate(form).size());
            form.name = "山田";
            form.roles = List.of("USER");
            assertTrue(validator.validate(form).isEmpty());
        }
    }

    record InputRow(String code) {}
    private final List<String> errors = new ArrayList<>();
    private final List<String> checked = new ArrayList<>();

    private void validateCode(String code) {
        checked.add(code);
    }

    private void accept(InputRow row) {
        String rawCode = row.code();
        if (rawCode == null || rawCode.isBlank()) {
            errors.add("商品コードが未入力です");
        } else {
            String code = rawCode.strip();
            validateCode(code);
        }
    }

    @Test
    void コードの前後を除去する仕様で空白だけの行を拒否する() {
        accept(new InputRow(" "));
        accept(new InputRow(" A10 "));
        assertEquals(List.of("商品コードが未入力です"), errors);
        assertEquals(List.of("A10"), checked);
    }
}
