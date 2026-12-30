package info.syachiku.samples;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DeliveryValidationTest {
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new DeliveryController()).build();

    @ParameterizedTest(name = "{0} name={1}, zip={2} -> {3}")
    @CsvSource(delimiter = '|', textBlock = """
            /all     | '' | ''      | [name/NotBlank, zip/NotBlank, zip/Pattern]
            /ordered | '' | ''      | [name/NotBlank, zip/NotBlank]
            /all     | '' | 12A     | [name/NotBlank, zip/Pattern]
            /ordered | '' | 12A     | [name/NotBlank]
            /all     | 田中 | 12A     | [zip/Pattern]
            /ordered | 田中 | 12A     | [zip/Pattern]
            /all     | 田中 | 0123456 | []
            /ordered | 田中 | 0123456 | []
            """)
    void reportByField(String url, String name, String zip, String expected)
            throws Exception {
        mvc.perform(post(url).param("name", name).param("zip", zip))
                .andExpect(status().isOk())
                .andExpect(content().string(expected));
    }
}
