package info.syachiku.beanconflict;

import java.util.Map;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

public final class ShippingConfigurations {
    private ShippingConfigurations() {
    }

    public record ShippingFee(int yen) {
    }

    public record Quote(ShippingFee fee) {
        public int feeYen() {
            return fee.yen();
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class StandardConfig {
        @Bean("standardShippingFee")
        ShippingFee standardFee() {
            return new ShippingFee(500);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class ConflictingExpressConfig {
        @Bean("standardShippingFee")
        ShippingFee expressFee() {
            return new ShippingFee(900);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class ExpressConfig {
        @Bean("expressShippingFee")
        ShippingFee expressFee() {
            return new ShippingFee(900);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class UnqualifiedConsumerConfig {
        @Bean
        Quote quote(ShippingFee fee) {
            return new Quote(fee);
        }
    }

    @Configuration(proxyBeanMethods = false)
    public static class QualifiedConsumerConfig {
        @Bean
        Quote quote(@Qualifier("expressShippingFee") ShippingFee fee) {
            return new Quote(fee);
        }
    }

    public static ConfigurableApplicationContext start(
            boolean allowOverrides, Class<?>... configurations) {
        var app = new SpringApplication(configurations);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.setRegisterShutdownHook(false);
        app.setDefaultProperties(Map.of(
                "spring.main.banner-mode", "off", "logging.level.root", "off"));
        return allowOverrides
                ? app.run("--spring.main.allow-bean-definition-overriding=true")
                : app.run();
    }
}
