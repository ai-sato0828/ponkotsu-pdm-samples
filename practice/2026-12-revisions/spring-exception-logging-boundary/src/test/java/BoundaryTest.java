import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.*;
import org.slf4j.LoggerFactory;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class BoundaryTest {
    private final SaveExamples service = new SaveExamples();
    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    private final Logger lower = (Logger) LoggerFactory.getLogger(SaveExamples.class);
    private final Logger upper = (Logger) LoggerFactory.getLogger(ApiExceptionHandler.class);

    @BeforeEach
    void start() {
        appender.start();
        lower.addAppender(appender);
        upper.addAppender(appender);
    }

    @AfterEach
    void end() {
        lower.detachAppender(appender);
        upper.detachAppender(appender);
        appender.stop();
    }

    @RestController
    static class SampleController {
        private final SaveExamples service = new SaveExamples();

        @PostMapping("/single")
        void single() {
            service.delegate();
        }

        @PostMapping("/double")
        void twice() {
            service.logAndThrow();
        }
    }

    @Test
    void messageAlone() {
        service.messageOnly();
        assertEquals(1, appender.list.size());
        assertEquals("Save failed: Connection refused", appender.list.get(0).getFormattedMessage());
        assertNull(appender.list.get(0).getThrowableProxy());
    }

    @Test
    void keepTheCause() {
        assertThrows(IllegalStateException.class, service::logAndThrow);
        assertEquals(1, appender.list.size());
        var error = appender.list.get(0).getThrowableProxy();
        assertEquals("java.lang.IllegalStateException", error.getClassName());
        assertEquals("java.sql.SQLException", error.getCause().getClassName());
    }

    private void perform(String path) throws Exception {
        var mvc = MockMvcBuilders.standaloneSetup(new SampleController())
                .setControllerAdvice(new ApiExceptionHandler()).build();
        mvc.perform(post(path)).andExpect(status().isInternalServerError())
                .andExpect(content().string("{\"code\":\"SYSTEM_ERROR\"}"));
    }

    @Test
    void singleEvent() throws Exception {
        perform("/single");
        assertEquals(1, appender.list.size());
        assertEquals("予期しないエラー", appender.list.get(0).getFormattedMessage());
        assertNotNull(appender.list.get(0).getThrowableProxy());
    }

    @Test
    void duplicateEvents() throws Exception {
        perform("/double");
        assertEquals(2, appender.list.size());
        assertEquals("利用者の保存に失敗", appender.list.get(0).getFormattedMessage());
        assertEquals("予期しないエラー", appender.list.get(1).getFormattedMessage());
    }
}
