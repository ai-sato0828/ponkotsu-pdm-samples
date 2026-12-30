package info.syachiku.samples;

import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.List;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = TaskSortTest.Config.class, properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.open-in-view=false",
        "spring.jpa.properties.hibernate.generate_statistics=true",
        "logging.level.org.hibernate=ERROR"})
@AutoConfigureMockMvc
class TaskSortTest {
    @Configuration
    @EnableAutoConfiguration
    @Import(TaskController.class)
    static class Config {}

    @Autowired Tasks tasks;
    @Autowired MockMvc mvc;
    @Autowired EntityManagerFactory factory;

    @BeforeEach
    void data() {
        LocalDate day = LocalDate.of(2027, 1, 15);
        tasks.deleteAll();
        tasks.saveAll(List.of(new WorkItem(13, day, 2), new WorkItem(11, day, 1),
                new WorkItem(14, day.plusDays(1), 3), new WorkItem(12, day, 2)));
    }

    @Test void firstPage() throws Exception {
        page("0", "[12,13]");
    }

    @Test void secondPage() throws Exception {
        page("1", "[11,14]");
    }

    private void page(String n, String ids) throws Exception {
        mvc.perform(get("/tasks").param("page", n).param("size", "2")
                        .param("sort", "deadline,asc", "priority,desc"))
                .andExpect(status().isOk()).andExpect(content().string(ids));
    }

    @Test void missingSortUsesId() throws Exception {
        mvc.perform(get("/tasks").param("size", "2"))
                .andExpect(status().isOk()).andExpect(content().string("[11,12]"));
    }

    @Test void oneValueTurnsAscIntoAKey() throws Exception {
        rejected("deadline,asc,priority,desc", "asc");
    }

    @Test void unknownKeyStopsBeforeQuery() throws Exception {
        rejected("cost,asc", "cost");
    }

    private void rejected(String value, String key) throws Exception {
        var stats = factory.unwrap(SessionFactory.class).getStatistics();
        long before = stats.getPrepareStatementCount();
        var response = mvc.perform(get("/tasks").param("sort", value))
                .andExpect(status().isBadRequest()).andReturn();
        var error = assertInstanceOf(ResponseStatusException.class,
                response.getResolvedException());
        assertEquals("Unknown sort key: " + key, error.getReason());
        assertEquals(before, stats.getPrepareStatementCount());
    }
}
