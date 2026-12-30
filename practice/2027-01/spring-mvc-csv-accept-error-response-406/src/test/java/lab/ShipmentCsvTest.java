package lab;

import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.HttpMediaTypeNotAcceptableException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ShipmentCsvTest {
    private static final MediaType CSV = MediaType.parseMediaType("text/csv");
    private static final MediaType PROBLEM = MediaType.APPLICATION_PROBLEM_JSON;

    static class RecordingErrors extends CsvErrors {
        int calls;

        @Override
        public ProblemDetail invalidDay() {
            calls++;
            return super.invalidDay();
        }
    }

    private final RecordingErrors errors = new RecordingErrors();
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new ShipmentCsvController())
            .setControllerAdvice(errors).build();

    @Test
    void validDayCsvOnly() throws Exception {
        checkCsv(CSV);
    }

    @Test
    void validDayBothTypes() throws Exception {
        checkCsv(CSV, PROBLEM);
    }

    private void checkCsv(MediaType... acceptable) throws Exception {
        var result = mvc.perform(get("/shipments.csv").param("day", "2026-02-28")
                        .accept(acceptable))
                .andExpect(status().isOk())
                .andExpect(handler().methodName("export"))
                .andExpect(content().contentTypeCompatibleWith(CSV))
                .andExpect(content().string("day,count\r\n2026-02-28,7\r\n"))
                .andReturn();
        assertThat(result.getResolvedException()).isNull();
        assertThat(errors.calls).isZero();
    }

    @Test
    void invalidDayCsvOnly() throws Exception {
        var result = mvc.perform(get("/shipments.csv").param("day", "2026-02-29")
                        .accept(CSV))
                .andExpect(status().isBadRequest())
                .andExpect(handler().methodName("export"))
                .andExpect(content().string("")).andReturn();
        assertThat(result.getResolvedException()).isInstanceOf(ShipmentCsvController.InvalidDay.class)
                .hasCauseInstanceOf(DateTimeParseException.class);
        assertThat(result.getResponse().getContentType()).isNull();
        assertThat(errors.calls).isZero();
    }

    @Test
    void invalidDayBothTypes() throws Exception {
        var result = mvc.perform(get("/shipments.csv").param("day", "2026-02-29")
                        .accept(CSV, PROBLEM))
                .andExpect(status().isBadRequest())
                .andExpect(handler().methodName("export"))
                .andExpect(content().contentTypeCompatibleWith(PROBLEM))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("day must be a valid ISO date"))
                .andReturn();
        assertThat(result.getResolvedException()).isInstanceOf(ShipmentCsvController.InvalidDay.class)
                .hasCauseInstanceOf(DateTimeParseException.class);
        assertThat(errors.calls).isOne();
    }

    @Test
    void errorFormatAloneCannotSelectCsvHandler() throws Exception {
        var result = mvc.perform(get("/shipments.csv").param("day", "2026-02-28")
                        .accept(PROBLEM))
                .andExpect(status().isNotAcceptable())
                .andExpect(content().string("")).andReturn();
        assertThat(result.getHandler()).isNull();
        assertThat(result.getResolvedException()).isInstanceOf(HttpMediaTypeNotAcceptableException.class);
        assertThat(result.getResponse().getContentType()).isNull();
        assertThat(errors.calls).isZero();
    }
}
