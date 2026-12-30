package lab;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.mock.web.MockServletConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.DispatcherServlet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class StockMappingsTest {
    private static final String EXPOSURE = "management.endpoints.web.exposure.include=mappings";

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    static class Base {}

    @TestInstance(TestInstance.Lifecycle.PER_CLASS)
    abstract class LocalContext {
        @Autowired MockMvc mvc;
        @Autowired WebApplicationContext context;

        @BeforeAll
        void initDispatcher() throws Exception {
            var dispatcher = context.getBean("dispatcherServlet", DispatcherServlet.class);
            if (dispatcher.getHandlerMappings() == null) {
                dispatcher.init(new MockServletConfig(context.getServletContext(), "dispatcherServlet"));
            }
            assertThat(dispatcher.getHandlerMappings()).isNotEmpty();
        }
    }

    private List<JsonNode> stockRoutes(MockMvc mvc) throws Exception {
        byte[] body = mvc.perform(get("/actuator/mappings"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        JsonNode contexts = new ObjectMapper().readTree(body).required("contexts");
        var routes = new ArrayList<JsonNode>();
        for (JsonNode context : contexts) {
            JsonNode servlets = context.required("mappings").required("dispatcherServlets");
            assertThat(servlets.required("dispatcherServlet").size()).isPositive();
            for (JsonNode entries : servlets) {
                for (JsonNode entry : entries) {
                    JsonNode details = entry.path("details");
                    JsonNode method = details.path("handlerMethod");
                    if (StockController.class.getName().equals(method.path("className").asText())
                            && "quantity".equals(method.path("name").asText())) {
                        routes.add(details.required("requestMappingConditions"));
                    }
                }
            }
        }
        return routes;
    }

    private void checkRegistered(MockMvc mvc) throws Exception {
        assertThat(stockRoutes(mvc)).singleElement().satisfies(route -> {
            assertThat(route.required("patterns").toString()).isEqualTo("[\"/api/stock/{code}\"]");
            assertThat(route.required("methods").toString()).isEqualTo("[\"GET\"]");
        });
    }

    @Nested
    @SpringBootTest(classes = Base.class, webEnvironment = SpringBootTest.WebEnvironment.MOCK,
            properties = EXPOSURE)
    @AutoConfigureMockMvc
    class WithoutController extends LocalContext {

        @Test
        void absentFromMappings() throws Exception {
            assertThat(stockRoutes(mvc)).isEmpty();
            mvc.perform(get("/api/stock/A12")).andExpect(status().isNotFound());
        }
    }

    @Nested
    @SpringBootTest(classes = {Base.class, StockController.class},
            webEnvironment = SpringBootTest.WebEnvironment.MOCK, properties = EXPOSURE)
    @AutoConfigureMockMvc
    class WithController extends LocalContext {

        @Test
        void missingPrefix() throws Exception {
            checkRegistered(mvc);
            mvc.perform(get("/stock/A12")).andExpect(status().isNotFound());
        }

        @Test
        void wrongMethod() throws Exception {
            checkRegistered(mvc);
            mvc.perform(post("/api/stock/A12")).andExpect(status().isMethodNotAllowed());
        }

        @Test
        void matchesBoth() throws Exception {
            checkRegistered(mvc);
            mvc.perform(get("/api/stock/A12"))
                    .andExpect(status().isOk())
                    .andExpect(handler().handlerType(StockController.class))
                    .andExpect(handler().methodName("quantity"))
                    .andExpect(content().string("A12=7"));
        }
    }
}
