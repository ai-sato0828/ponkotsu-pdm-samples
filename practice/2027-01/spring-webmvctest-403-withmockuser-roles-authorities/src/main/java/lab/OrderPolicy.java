package lab;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration(proxyBeanMethods = false)
public class OrderPolicy {
    @Bean
    SecurityFilterChain orders(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(rules -> rules
                        .requestMatchers(HttpMethod.GET, "/orders").hasAuthority("ORDER_READ")
                        .anyRequest().denyAll())
                .httpBasic(withDefaults())
                .build();
    }
}
