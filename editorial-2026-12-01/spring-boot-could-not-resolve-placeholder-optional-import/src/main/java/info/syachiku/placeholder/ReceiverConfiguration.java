package info.syachiku.placeholder;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableAutoConfiguration
public class ReceiverConfiguration {
    @Bean
    OrderReceiver orderReceiver(@Value("${demo.orders.receiver}") String receiver) {
        return new OrderReceiver(receiver);
    }

    record OrderReceiver(String name) {}
}
