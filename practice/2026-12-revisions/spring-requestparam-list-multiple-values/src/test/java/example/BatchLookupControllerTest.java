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
                .andExpect(status().isOk()).andExpect(content().string("[10]"));
    }

    @Test
    void listCollectsRepeatedParameterValues() throws Exception {
        mvc.perform(get("/orders").param("id", "10", "20"))
                .andExpect(status().isOk()).andExpect(content().string("[10,20]"));
    }

    @Test
    void listSplitsASingleCommaDelimitedValueInThisMvcSetup() throws Exception {
        mvc.perform(get("/orders").param("id", "10,20"))
                .andExpect(status().isOk()).andExpect(content().string("[10,20]"));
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
                .andExpect(status().isOk()).andExpect(content().string("[]"));
    }

    @Test
    void emptyBracketsAreAFallbackName() throws Exception {
        mvc.perform(get("/orders").param("id[]", "10", "20"))
                .andExpect(status().isOk()).andExpect(content().string("[10,20]"));
    }

    @Test
    void indexedNamesAreNotTheRequestedName() throws Exception {
        mvc.perform(get("/orders").param("id[0]", "10").param("id[1]", "20"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void aPlainNameHidesTheBracketedValue() throws Exception {
        mvc.perform(get("/orders").param("id", "10").param("id[]", "20"))
                .andExpect(status().isOk()).andExpect(content().string("[10]"));
    }

    @Test
    void repeatedEmptyValuesBecomeNullElements() throws Exception {
        mvc.perform(get("/orders").param("id", "10", ""))
                .andExpect(status().isOk()).andExpect(content().string("[10,null]"));
        mvc.perform(get("/orders").param("id", "", ""))
                .andExpect(status().isOk()).andExpect(content().string("[null,null]"));
    }

    @Test
    void checkedRouteKeepsOneOrMoreIdsInOrder() throws Exception {
        mvc.perform(get("/checked/orders").param("id", "20"))
                .andExpect(status().isOk()).andExpect(content().string("[20]"));
        mvc.perform(get("/checked/orders").param("id", "20", "10"))
                .andExpect(status().isOk()).andExpect(content().string("[20,10]"));
    }

    @Test
    void checkedRouteRejectsMissingEmptyOrPartiallyEmptyIds() throws Exception {
        mvc.perform(get("/checked/orders")).andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id", "")).andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id", "10", "")).andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id", "", "")).andExpect(status().isBadRequest());
    }

    @Test
    void checkedRouteRejectsOtherNamesAndCommaSeparatedInput() throws Exception {
        mvc.perform(get("/checked/orders").param("id", "10").param("id[]", "20"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id[]", "10", "20"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id", "10").param("id[1]", "20"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/checked/orders").param("id", "10,20"))
                .andExpect(status().isBadRequest());
    }
}
