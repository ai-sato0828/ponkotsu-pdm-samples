package example;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EnvApplication {
    public static void main(String[] args) {
        SpringApplication.run(EnvApplication.class, args);
    }

    @Bean
    ApplicationRunner report(@Value("${DEMO_WAREHOUSE:default}") String injected) {
        return args -> System.out.printf("RESULT present=%s injected=<%s> normalized=<%s>%n",
                System.getenv().containsKey("DEMO_WAREHOUSE"), injected, fallbackForBlank(injected));
    }

    static String fallbackForBlank(String warehouse) {
        return warehouse.isBlank() ? "default" : warehouse;
    }
}
