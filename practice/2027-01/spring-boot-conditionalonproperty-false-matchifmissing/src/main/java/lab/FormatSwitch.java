package lab;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public final class FormatSwitch {
    public interface Formatter {
        String line(int item, int quantity);
    }

    public record Report(Formatter formatter) {
        public String print() {
            return formatter.line(42, 7);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class Loose {
        @Bean
        @ConditionalOnProperty(prefix = "report", name = "csv")
        Formatter csv() {
            return (item, quantity) -> item + "," + quantity;
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class Explicit {
        @Bean
        @ConditionalOnProperty(prefix = "report", name = "csv", havingValue = "true")
        Formatter csv() {
            return (item, quantity) -> item + "," + quantity;
        }

        @Bean
        @ConditionalOnProperty(prefix = "report", name = "csv",
                havingValue = "false", matchIfMissing = true)
        Formatter text() {
            return (item, quantity) -> "商品" + item + " 在庫" + quantity;
        }
    }
}
