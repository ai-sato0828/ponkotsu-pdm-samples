package info.syachiku.samples;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class NoticeTest {
    private final MockMvc mvc = MockMvcBuilders
            .standaloneSetup(new NoticeController()).build();

    @Test void plainModelIsNotInRedirectAttributes() throws Exception {
        mvc.perform(post("/plain"))
                .andExpect(redirectedUrl("/orders/42")).andExpect(flash().attributeCount(0));
        mvc.perform(get("/orders/42")).andExpect(content().string("none"));
    }

    @Test void regularAttributeIsVisibleInLocation() throws Exception {
        mvc.perform(post("/query"))
                .andExpect(redirectedUrl("/orders/42?notice=saved"))
                .andExpect(flash().attributeCount(0));
    }

    @Test void sameSessionReceivesMessageOnlyOnce() throws Exception {
        var result = mvc.perform(post("/flash"))
                .andExpect(status().isFound()).andExpect(redirectedUrl("/orders/42"))
                .andExpect(flash().attribute("notice", "saved")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/orders/42").session(session)).andExpect(content().string("saved"));
        mvc.perform(get("/orders/42").session(session)).andExpect(content().string("none"));
    }

    @Test void differentSessionCannotReceiveMessage() throws Exception {
        mvc.perform(post("/flash")).andExpect(flash().attribute("notice", "saved"));
        mvc.perform(get("/orders/42")).andExpect(content().string("none"));
    }

    @Test void differentOrderDoesNotConsumeTheFlash() throws Exception {
        var result = mvc.perform(post("/flash")).andReturn();
        var session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session);
        mvc.perform(get("/orders/99").session(session)).andExpect(content().string("none"));
        mvc.perform(get("/orders/42").session(session)).andExpect(content().string("saved"));
    }
}
