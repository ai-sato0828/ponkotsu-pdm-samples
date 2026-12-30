import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.util.UUID;
import org.h2.jdbcx.JdbcDataSource;
import org.junit.jupiter.api.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class InquiryFlowTest {
    private Connection keeper;
    private MockMvc mvc;

    @BeforeEach
    void prepare() throws Exception {
        var source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID());
        keeper = source.getConnection();
        try (var st = keeper.createStatement()) {
            st.execute("create table inquiries(id int primary key, title varchar(100), status varchar(12))");
            st.execute("""
                    insert into inquiries values
                    (3, '設定相談', '受付済み'),
                    (2, '書類の差し替え', '対応中'),
                    (1, 'ログイン方法', '受付済み')
                    """);
        }
        var repository = new InquiryRepository(source);
        var service = new InquiryService(repository);
        mvc = MockMvcBuilders.standaloneSetup(new InquiryController(service)).build();
    }

    @AfterEach
    void close() throws Exception {
        if (keeper != null) keeper.close();
    }

    @Test
    void accepted() throws Exception {
        String expected;
        try (var in = getClass().getResourceAsStream("/accepted.json")) {
            assertNotNull(in);
            expected = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        mvc.perform(get("/api/inquiries").param("status", "受付済み"))
                .andExpect(status().isOk())
                .andExpect(content().json(expected, org.springframework.test.json.JsonCompareMode.STRICT));
    }

    @Test
    void completed() throws Exception {
        mvc.perform(get("/api/inquiries").param("status", "完了"))
                .andExpect(status().isOk()).andExpect(content().string("[]"));
    }

    @Test
    void missingStatus() throws Exception {
        mvc.perform(get("/api/inquiries")).andExpect(status().isBadRequest());
    }

    @Test
    void inProgress() throws Exception {
        mvc.perform(get("/api/inquiries").param("status", "対応中"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(2));
    }
}
