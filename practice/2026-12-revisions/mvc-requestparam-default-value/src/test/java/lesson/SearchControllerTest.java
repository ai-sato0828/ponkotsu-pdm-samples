package lesson;

import jakarta.servlet.ServletException;
import java.net.URI;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = SearchControllerTest.Application.class)
@AutoConfigureMockMvc
class SearchControllerTest {
    @SpringBootConfiguration
    @EnableAutoConfiguration
    @Import(SearchController.class)
    static class Application {}

    @Autowired MockMvc mvc;

    @ParameterizedTest
    @CsvSource({
        "'',            400, 200, ALL:0",
        "?keyword=,     400, 200, ALL:0",
        "?keyword=%20,  400, 400, ERROR",
        "?keyword=A,    200, 200, A:0"
    })
    void requiredAndDefault(String query, int required, int defaults, String expected) throws Exception {
        var first = mvc.perform(get(URI.create("/api/employees" + query)))
                .andExpect(status().is(required)).andReturn();
        var second = mvc.perform(get(URI.create("/defaults/api/employees" + query)))
                .andExpect(status().is(defaults)).andReturn();
        if (required == 200) assertEquals("A:0", first.getResponse().getContentAsString());
        else if (query.isEmpty()) assertInstanceOf(MissingServletRequestParameterException.class,
                first.getResolvedException());
        else assertInstanceOf(HandlerMethodValidationException.class, first.getResolvedException());
        if (defaults == 200) assertEquals(expected, second.getResponse().getContentAsString());
        else assertInstanceOf(HandlerMethodValidationException.class, second.getResolvedException());
    }

    @Test
    void optionalAndValidOnly() throws Exception {
        mvc.perform(get("/optional")).andExpect(status().isOk()).andExpect(content().string("missing"));
        mvc.perform(get("/optional").param("keyword", "")).andExpect(status().isOk())
                .andExpect(content().string("given:"));
        for (String uri : new String[]{"/checked", "/checked?keyword="}) {
            var result = mvc.perform(get(URI.create(uri))).andExpect(status().isBadRequest()).andReturn();
            assertInstanceOf(HandlerMethodValidationException.class, result.getResolvedException());
        }
        mvc.perform(get("/valid-only").param("keyword", "")).andExpect(status().isOk())
                .andExpect(content().string("given:"));
    }

    @Test
    void positiveLimit() throws Exception {
        mvc.perform(get("/api/orders").param("customerCode", "A").param("limit", "1"))
                .andExpect(status().isOk()).andExpect(content().string("A:1"));
        mvc.perform(get("/api/orders").param("customerCode", "A").param("limit", "0"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/orders").param("customerCode", " ").param("limit", "1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void badBindingResultPosition() {
        ServletException ex = assertThrows(ServletException.class,
                () -> mvc.perform(get("/broken").param("keyword", "A")));
        IllegalStateException cause = assertInstanceOf(IllegalStateException.class, ex.getCause());
        assertTrue(cause.getMessage().contains("BindingResult"));
    }

    @Test
    void formCollectsErrors() throws Exception {
        mvc.perform(get("/form").param("size", "101")).andExpect(status().isOk())
                .andExpect(content().string("size"));
        mvc.perform(get("/form").param("size", "100")).andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void sameBodyDifferentException() throws Exception {
        String bad = "{\"itemCode\":\"\"}";
        var first = mvc.perform(post("/dto-only").contentType("application/json").content(bad))
                .andExpect(status().isBadRequest()).andReturn();
        var single = assertInstanceOf(MethodArgumentNotValidException.class, first.getResolvedException());
        assertEquals("itemCode", single.getBindingResult().getFieldError().getField());
        var second = mvc.perform(post("/dto-and-query").param("channel", "web")
                .contentType("application/json").content(bad)).andExpect(status().isBadRequest()).andReturn();
        var grouped = assertInstanceOf(HandlerMethodValidationException.class, second.getResolvedException());
        assertEquals("itemCode", grouped.getBeanResults().get(0).getFieldError().getField());
        assertTrue(grouped.getValueResults().isEmpty());
    }

    @Test
    void validBodyAndQuery() throws Exception {
        String good = "{\"itemCode\":\"SKU-01\"}";
        mvc.perform(post("/dto-only").contentType("application/json").content(good))
                .andExpect(status().isOk()).andExpect(content().string("accepted"));
        mvc.perform(post("/dto-and-query").param("channel", "web")
                .contentType("application/json").content(good)).andExpect(status().isOk());
        var result = mvc.perform(post("/dto-and-query").param("channel", "")
                .contentType("application/json").content(good)).andExpect(status().isBadRequest()).andReturn();
        var fields = assertInstanceOf(HandlerMethodValidationException.class, result.getResolvedException());
        assertEquals(1, fields.getValueResults().size());
        assertTrue(fields.getBeanResults().isEmpty());
    }
}
