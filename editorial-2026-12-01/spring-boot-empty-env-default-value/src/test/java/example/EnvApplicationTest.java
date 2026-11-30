package example;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnvApplicationTest {
    @ParameterizedTest
    @CsvSource({"'',default", "'  ',default", "east,east", "default,default"})
    void normalizesBlankOnly(String input, String result) {
        assertEquals(result, EnvApplication.fallbackForBlank(input));
    }
}
