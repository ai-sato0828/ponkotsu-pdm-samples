package lab;

import lab.QuoteService.Mode;
import lab.QuoteService.Quote;
import lab.QuoteService.Source;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuoteLogTest {
    @EnableAspectJAutoProxy
    @Import({QuoteService.class, QuoteLog.class, Counter.class})
    static class Config {}

    record Counter(QuoteService service) {
        Quote ask(Mode mode) {
            return service.quote(mode);
        }
    }

    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(Config.class);
    private final Counter counter = context.getBean(Counter.class);
    private final QuoteLog log = context.getBean(QuoteLog.class);

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void returnsCurrentPrice() {
        assertThat(counter.ask(Mode.NORMAL)).isEqualTo(new Quote(1250, Source.CURRENT));
        assertThat(log.beforeFix).containsExactly("SUCCESS");
        assertThat(log.afterFix).containsExactlyInAnyOrder("END", "CURRENT_PRICE");
    }

    @Test
    void exceptionReachesCaller() {
        assertThatThrownBy(() -> counter.ask(Mode.STOP))
                .isExactlyInstanceOf(IllegalStateException.class)
                .hasMessage("price unavailable");
        assertThat(log.beforeFix).containsExactly("SUCCESS");
        assertThat(log.afterFix).containsExactlyInAnyOrder("END", "FAILED:IllegalStateException");
    }

    @Test
    void catchesFailureAndReturnsPreviousPrice() {
        assertThat(counter.ask(Mode.USE_PREVIOUS))
                .isEqualTo(new Quote(1200, Source.PREVIOUS));
        assertThat(log.beforeFix).containsExactly("SUCCESS");
        assertThat(log.afterFix).containsExactlyInAnyOrder("END", "PREVIOUS_PRICE");
    }
}
