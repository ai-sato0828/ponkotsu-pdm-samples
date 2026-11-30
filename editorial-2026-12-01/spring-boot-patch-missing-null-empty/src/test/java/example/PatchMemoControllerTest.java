package example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PatchMemoControllerTest {
    private MockMvc mvc;

    @BeforeEach
    void resetsSyntheticOrder() {
        mvc = MockMvcBuilders.standaloneSetup(new PatchMemoController()).build();
    }

    @Test
    void omittedMemoIncorrectlyClearedBeforeFix() throws Exception {
        sendAndCheck("/before/orders/1", "{}", "{\"memo\":null}");
    }

    @Test
    void omittedMemoPreservesStoredValue() throws Exception {
        sendAndCheck("/orders/1", "{}", "{\"memo\":\"置き配不可\"}");
    }

    @Test
    void explicitNullClearsMemo() throws Exception {
        sendAndCheck("/orders/1", "{\"memo\":null}", "{\"memo\":null}");
    }

    @Test
    void emptyTextIsStoredAsEmptyText() throws Exception {
        sendAndCheck("/orders/1", "{\"memo\":\"\"}", "{\"memo\":\"\"}");
    }

    @Test
    void textReplacesMemo() throws Exception {
        sendAndCheck("/orders/1", "{\"memo\":\"受付渡し\"}", "{\"memo\":\"受付渡し\"}");
    }

    @Test
    void nonTextDoesNotModifyStoredOrder() throws Exception {
        mvc.perform(patch("/orders/1").contentType(APPLICATION_JSON).content("{\"memo\":7}"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/orders/1")).andExpect(content().json("{\"memo\":\"置き配不可\"}"));
    }

    private void sendAndCheck(String path, String input, String output) throws Exception {
        mvc.perform(patch(path).contentType(APPLICATION_JSON).content(input))
                .andExpect(status().isOk()).andExpect(content().json(output));
        mvc.perform(get("/orders/1")).andExpect(status().isOk()).andExpect(content().json(output));
    }
}
