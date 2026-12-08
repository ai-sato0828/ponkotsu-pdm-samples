package info.syachiku.profiles;

import org.springframework.boot.SpringBootConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

@SpringBootConfiguration(proxyBeanMethods = false)
public class ProfileIncludeApplication {
    @Bean
    @Profile("metrics")
    String metricsMarker() {
        return "metrics enabled";
    }
}
