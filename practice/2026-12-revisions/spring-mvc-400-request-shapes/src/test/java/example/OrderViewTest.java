package example;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class OrderViewTest {
    @Autowired MockMvc mockMvc;

    @Test
    void statusがなければ400になる() throws Exception {
        mockMvc.perform(get("/orders"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void statusがあれば画面を表示できる() throws Exception {
        mockMvc.perform(get("/orders")
                        .param("status", "WAITING"))
                .andExpect(status().isOk())
                .andExpect(view().name("orders/list"));
    }

    @Test
    void 数値でないIDなら型変換エラーになる() throws Exception {
        MvcResult result = mockMvc.perform(get("/orders/abc"))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(result.getResolvedException())
                .isInstanceOf(MethodArgumentTypeMismatchException.class);
        MethodArgumentTypeMismatchException error =
                (MethodArgumentTypeMismatchException) result.getResolvedException();
        assertThat(error.getName()).isEqualTo("orderId");
        assertThat(error.getValue()).isEqualTo("abc");
    }

    @Test
    void 読めるJSONでも数量ゼロはValidationエラーになる() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":10,\"quantity\":0}"))
                .andExpect(status().isBadRequest())
                .andReturn();

        assertThat(result.getResolvedException())
                .isInstanceOf(MethodArgumentNotValidException.class);
        MethodArgumentNotValidException error =
                (MethodArgumentNotValidException) result.getResolvedException();
        assertThat(error.getBindingResult().getFieldErrors())
                .extracting("field").containsExactly("quantity");
    }

    @Test
    void 一覧のHTMLに状態を出す() throws Exception {
        mockMvc.perform(get("/orders").param("status", "WAITING"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<li>WAITING</li>")));
    }
}
