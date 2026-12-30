package lab;

import java.util.List;

import lab.mismatch.BrokenQueries;
import lab.store.OrderQueries;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.repository.config.BootstrapMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.MissingServletRequestParameterException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(classes = {OrderLookupTest.Working.class, OrderController.class},
        webEnvironment = SpringBootTest.WebEnvironment.MOCK,
        properties = {"spring.datasource.url=jdbc:h2:mem:orders",
                "spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.open-in-view=false"})
@AutoConfigureMockMvc
class OrderLookupTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = Purchase.class)
    @EnableJpaRepositories(basePackageClasses = OrderQueries.class, bootstrapMode = BootstrapMode.DEFAULT)
    static class Working {}

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EntityScan(basePackageClasses = Purchase.class)
    @EnableJpaRepositories(basePackageClasses = BrokenQueries.class, bootstrapMode = BootstrapMode.DEFAULT)
    static class Mismatched {}

    @Autowired MockMvc mvc;

    @BeforeAll
    static void seed(@Autowired OrderQueries queries) {
        queries.saveAll(List.of(new Purchase(42, "A12"), new Purchase(43, "B90")));
    }

    @Test
    void codeReachesTheQuery() throws Exception {
        mvc.perform(get("/orders").param("code", "A12"))
                .andExpect(status().isOk())
                .andExpect(handler().methodName("orders"))
                .andExpect(content().string("[42]"));
    }

    @Test
    void unknownCodeIsAnEmptyResult() throws Exception {
        mvc.perform(get("/orders").param("code", "X00"))
                .andExpect(status().isOk()).andExpect(content().string("[]"));
    }

    @Test
    void repositoryNameDoesNotSupplyHttpCode() throws Exception {
        var result = mvc.perform(get("/orders").param("customerCode", "A12"))
                .andExpect(status().isBadRequest()).andReturn();
        assertThat(result.getResolvedException())
                .isInstanceOfSatisfying(MissingServletRequestParameterException.class,
                        error -> assertThat(error.getParameterName()).isEqualTo("code"));
    }

    @Test
    void missingCodeIsBadRequest() throws Exception {
        var result = mvc.perform(get("/orders")).andExpect(status().isBadRequest()).andReturn();
        assertThat(result.getResolvedException())
                .isInstanceOfSatisfying(MissingServletRequestParameterException.class,
                        error -> assertThat(error.getParameterName()).isEqualTo("code"));
    }

    @Test
    void mismatchedQueryFailsWhenInvoked() {
        new ApplicationContextRunner().withUserConfiguration(Mismatched.class)
                .withPropertyValues("spring.datasource.url=jdbc:h2:mem:broken",
                        "spring.jpa.hibernate.ddl-auto=create-drop")
                .run(context -> {
                    assertThat(context).hasNotFailed().hasSingleBean(BrokenQueries.class);
                    var broken = context.getBean(BrokenQueries.class);
                    assertThatThrownBy(() -> broken.orderIds("A12"))
                            .hasRootCauseExactlyInstanceOf(org.hibernate.QueryParameterException.class)
                            .hasStackTraceContaining("No argument for named parameter")
                            .hasStackTraceContaining("customerCode");
                });
    }
}
