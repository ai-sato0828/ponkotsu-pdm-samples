package example;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class OrderErrorHandlersTest {
    @Test
    void higherPriorityFallbackHidesSpecific404() throws Exception {
        mvc(0).perform(get("/orders/missing"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("{\"code\":\"UNEXPECTED_ERROR\"}"));
    }

    @Test
    void higherPrioritySpecificAdviceReturns404() throws Exception {
        mvc(100).perform(get("/orders/missing"))
                .andExpect(status().isNotFound())
                .andExpect(content().json("{\"code\":\"ORDER_NOT_FOUND\"}"));
    }

    @Test
    void unrelatedFailureStillReturns500() throws Exception {
        mvc(100).perform(get("/orders/failure"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().json("{\"code\":\"UNEXPECTED_ERROR\"}"));
    }

    private MockMvc mvc(int fallbackOrder) {
        return MockMvcBuilders.standaloneSetup(new OrderErrorHandlers.Orders())
                .setControllerAdvice(new OrderErrorHandlers.FallbackAdvice(fallbackOrder),
                        new OrderErrorHandlers.MissingOrderAdvice())
                .build();
    }
}
