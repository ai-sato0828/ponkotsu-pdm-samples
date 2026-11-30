package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderQuoteController.class)
class OrderQuoteHttpTest {
    @Autowired
    MockMvc mvc;

    @Test
    void acceptsTwoItems() throws Exception {
        mvc.perform(get("/orders/101/quote").param("quantity", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderId").value(101))
                .andExpect(jsonPath("$.totalYen").value(800));
    }

    @Test
    void rejectsZeroItems() throws Exception {
        mvc.perform(get("/orders/101/quote").param("quantity", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("QUANTITY_TOO_SMALL"));
    }
}
