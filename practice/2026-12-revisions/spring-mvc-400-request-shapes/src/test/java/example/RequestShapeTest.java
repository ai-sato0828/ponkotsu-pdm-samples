package example;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// 各テストが専用のControllerだけを読み込む。アプリ本体へのルート追加は行わない。
class RequestShapeTest {
    @RestController
    class OptionalStatusController {
        @GetMapping("/orders")
        String list(@RequestParam(name = "status", required = false) String status) {
            return status == null ? "ALL" : status;
        }
    }

    @RestController
    class RequiredStatusController {
        @GetMapping("/orders")
        String list(@RequestParam("status") String status) {
            return status;
        }
    }

    @RestController
    class OrderDateController {
        @GetMapping("/orders")
        String byDate(@RequestParam("orderDate")
                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate orderDate) {
            return orderDate.toString();
        }
    }

    @RestController
    class OrderJsonController {
        @PostMapping("/api/orders")
        String create(@RequestBody OrderRequest request) {
            return request.customerId() + ":" + request.quantity();
        }
    }

    record OrderRequest(Long customerId, Integer quantity) {}

    @Test
    void 検索条件が任意なら未送信時に全件を選べる() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new OptionalStatusController()).build();
        mvc.perform(get("/orders"))
                .andExpect(status().isOk()).andExpect(content().string("ALL"));
        mvc.perform(get("/orders").param("status", "WAITING"))
                .andExpect(status().isOk()).andExpect(content().string("WAITING"));
    }

    @Test
    void 項目名が違えば値があっても必須項目の不足になる() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new RequiredStatusController()).build();
        var result = mvc.perform(get("/orders").param("orderStatus", "WAITING"))
                .andExpect(status().isBadRequest()).andReturn();
        assertThat(result.getResolvedException())
                .isInstanceOf(MissingServletRequestParameterException.class);
        var e = (MissingServletRequestParameterException) result.getResolvedException();
        assertThat(e.getParameterName()).isEqualTo("status");
        mvc.perform(get("/orders").param("status", "WAITING"))
                .andExpect(status().isOk()).andExpect(content().string("WAITING"));
    }

    @Test
    void 日付は同じ値でも区切りが違えば失敗する() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new OrderDateController()).build();
        var result = mvc.perform(get("/orders").param("orderDate", "2026/04/01"))
                .andExpect(status().isBadRequest()).andReturn();
        assertThat(result.getResolvedException())
                .isInstanceOf(MethodArgumentTypeMismatchException.class);
        mvc.perform(get("/orders").param("orderDate", "2026-04-01"))
                .andExpect(status().isOk()).andExpect(content().string("2026-04-01"));
    }

    @Test
    void JSONの数量を整数として読めるか() throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new OrderJsonController()).build();
        var result = mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":10,\"quantity\":\"二個\"}"))
                .andExpect(status().isBadRequest()).andReturn();
        assertThat(result.getResolvedException())
                .isInstanceOf(org.springframework.http.converter.HttpMessageNotReadableException.class);
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"customerId\":10,\"quantity\":2}"))
                .andExpect(status().isOk()).andExpect(content().string("10:2"));
    }
}
