import org.junit.jupiter.api.Test;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MappingTest {
    @Test
    void pathCombinesBothMappings() throws Exception {
        var mvc = standaloneSetup(new OrderController()).build();
        mvc.perform(get("/admin/orders/detail/7")).andExpect(status().isOk())
                .andExpect(model().attribute("order", "注文7"))
                .andExpect(view().name("order/detail"));
    }

    @Test
    void viewNameIsNotARequestMapping() throws Exception {
        standaloneSetup(new OrderController()).build().perform(get("/order/detail"))
                .andExpect(status().isNotFound());
    }

    @Test
    void noControllerMarker() throws Exception {
        standaloneSetup(new plain.ReportController()).build().perform(get("/reports"))
                .andExpect(status().isNotFound());
    }

    @Test
    void controllerMarker() throws Exception {
        standaloneSetup(new annotated.ReportController()).build().perform(get("/reports"))
                .andExpect(status().isOk()).andExpect(view().name("report/list"));
    }
}
