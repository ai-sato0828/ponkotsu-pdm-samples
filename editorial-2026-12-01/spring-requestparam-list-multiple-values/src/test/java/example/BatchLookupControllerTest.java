package example;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BatchLookupControllerTest {
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new BatchLookupController()).build();

    @Test
    void scalarDropsTheSecondIdInThisMvcSetup() throws Exception {
        mvc.perform(get("/before/orders").param("id", "10", "20"))
                .andExpect(status().isOk()).andExpect(content().json("[10]"));
    }

    @Test
    void listCollectsRepeatedParameterValues() throws Exception {
        mvc.perform(get("/orders").param("id", "10", "20"))
                .andExpect(status().isOk()).andExpect(content().json("[10,20]"));
    }

    @Test
    void listSplitsASingleCommaDelimitedValueInThisMvcSetup() throws Exception {
        mvc.perform(get("/orders").param("id", "10,20"))
                .andExpect(status().isOk()).andExpect(content().json("[10,20]"));
    }

    @Test
    void listRejectsMixedRepeatedAndDelimitedValues() throws Exception {
        mvc.perform(get("/orders").param("id", "10,20", "30"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listRejectsNonNumericValue() throws Exception {
        mvc.perform(get("/orders").param("id", "10", "x"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void requiredRejectsMissingParameterButAllowsEmptyListInThisMvcSetup() throws Exception {
        mvc.perform(get("/orders")).andExpect(status().isBadRequest());
        mvc.perform(get("/orders").param("id", ""))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
    }
}
