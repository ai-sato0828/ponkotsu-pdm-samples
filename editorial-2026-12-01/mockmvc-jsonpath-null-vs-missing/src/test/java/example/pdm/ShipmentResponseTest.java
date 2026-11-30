package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ShipmentResponseTest {
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new ShipmentResponseController())
            .build();

    @Test
    void missingTrackingNumberHasNoPath() throws Exception {
        mvc.perform(get("/shipments/101"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingNumber").doesNotHaveJsonPath());
    }

    @Test
    void explicitNullKeepsThePath() throws Exception {
        mvc.perform(get("/shipments/102"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingNumber").hasJsonPath())
                .andExpect(jsonPath("$.trackingNumber").value(nullValue()));
    }

    @Test
    void valueHasPathAndText() throws Exception {
        mvc.perform(get("/shipments/103"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trackingNumber").exists())
                .andExpect(jsonPath("$.trackingNumber").value("TEST-103"));
    }

    @Test
    void weakAssertionAlsoPassesForExplicitNull() throws Exception {
        mvc.perform(get("/shipments/101"))
                .andExpect(jsonPath("$.trackingNumber").doesNotExist());
        mvc.perform(get("/shipments/102"))
                .andExpect(jsonPath("$.trackingNumber").doesNotExist());
        assertThrows(AssertionError.class, () -> mvc.perform(get("/shipments/102"))
                .andExpect(jsonPath("$.trackingNumber").doesNotHaveJsonPath()));
    }
}
