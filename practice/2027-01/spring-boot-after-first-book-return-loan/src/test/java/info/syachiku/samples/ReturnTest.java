package info.syachiku.samples;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = ReturnTest.Config.class)
@AutoConfigureMockMvc
class ReturnTest {
    @Configuration
    @EnableAutoConfiguration
    @Import({ReturnService.class, LoanController.class})
    static class Config {}

    @Autowired JdbcTemplate db;
    @Autowired MockMvc mvc;
    @Autowired ReturnService service;

    @BeforeEach
    void reset() {
        db.execute("drop table if exists loans");
        db.execute("drop table if exists books");
        db.execute("create table books(id bigint primary key, stock int, capacity int)");
        db.execute("create table loans(id bigint primary key, book_id bigint, returned boolean)");
        db.update("insert into books values(7, 2, 4)");
        db.update("insert into loans values(42, 7, false)");
    }

    private void verify(boolean returned, int stock) {
        assertEquals(returned, db.queryForObject(
                "select returned from loans where id = 42", Boolean.class));
        assertEquals(stock, db.queryForObject(
                "select stock from books where id = 7", Integer.class));
    }

    @Test void firstReturn() throws Exception {
        mvc.perform(post("/loans/42/return"))
                .andExpect(status().isNoContent()).andExpect(content().string(""));
        verify(true, 3);
    }

    @Test void repeatedReturn() throws Exception {
        mvc.perform(post("/loans/42/return")).andExpect(status().isNoContent());
        mvc.perform(post("/loans/42/return")).andExpect(status().isConflict());
        verify(true, 3);
    }

    @Test void unknownLoan() throws Exception {
        mvc.perform(post("/loans/99/return")).andExpect(status().isNotFound());
        verify(false, 2);
    }

    @Test void stockFailureRollsBackReturn() {
        db.update("update books set capacity = 2 where id = 7");
        var ex = assertThrows(IllegalStateException.class, () -> service.giveBack(42));
        assertEquals("在庫を戻せません", ex.getMessage());
        verify(false, 2);
    }
}
