package example;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ImportControllerTest {
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ImportController()).build();

    @Test
    void beforeAcceptedZeroBytes() throws Exception {
        mvc.perform(multipart("/before/imports").file(file("file", "empty.csv", "")))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"code\":\"ACCEPTED\",\"size\":0}"));
    }

    @Test
    void absentFilePartFailsBeforeControllerBody() throws Exception {
        mvc.perform(multipart("/imports"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertInstanceOf(MissingServletRequestPartException.class,
                        result.getResolvedException()));
    }

    @Test
    void wrongPartNameAlsoFailsBeforeControllerBody() throws Exception {
        mvc.perform(multipart("/imports").file(file("csv", "orders.csv", "id\n1\n")))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertInstanceOf(MissingServletRequestPartException.class,
                        result.getResolvedException()));
    }

    @Test
    void presentZeroByteFileReturnsDomainError() throws Exception {
        mvc.perform(multipart("/imports").file(file("file", "empty.csv", "")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().json("{\"code\":\"EMPTY_FILE\",\"size\":0}"));
    }

    @Test
    void emptyFilenameAndBodyIsPresentButEmpty() throws Exception {
        mvc.perform(multipart("/imports").file(file("file", "", "")))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().json("{\"code\":\"EMPTY_FILE\",\"size\":0}"));
    }

    @Test
    void presentNonemptyFileReachesController() throws Exception {
        mvc.perform(multipart("/imports").file(file("file", "orders.csv", "id\n1\n")))
                .andExpect(status().isOk())
                .andExpect(content().json("{\"code\":\"ACCEPTED\",\"size\":5}"));
    }

    private MockMultipartFile file(String name, String filename, String content) {
        return new MockMultipartFile(name, filename, "text/csv",
                content.getBytes(StandardCharsets.UTF_8));
    }
}
