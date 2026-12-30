package lab;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReportHeadingTest {
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withPropertyValues("report.branch=東京支店")
            .withUserConfiguration(FieldHeading.class, ReportHeading.class, MonthlyReport.class);

    @Test
    void manualInstanceInsideRunningContextStillHasNoValue() {
        runner.run(context -> {
            var manual = new FieldHeading();
            var managed = context.getBean(FieldHeading.class);
            assertThat(context.getEnvironment().getProperty("report.branch")).isEqualTo("東京支店");
            assertThat(manual).isNotSameAs(managed);
            assertThat(manual.branch()).isNull();
            assertThat(manual.currentTitle()).isEqualTo("null 月報");
            assertThat(managed.branch()).isEqualTo("東京支店");
        });
    }

    @Test
    void fieldIsInjectedAfterConstructor() {
        runner.run(context -> {
            var managed = context.getBean(FieldHeading.class);
            assertThat(managed.initialTitle()).isEqualTo("null 月報");
            assertThat(managed.currentTitle()).isEqualTo("東京支店 月報");
        });
    }

    @Test
    void constructorCanUseResolvedBranch() {
        runner.run(context -> {
            var report = context.getBean(MonthlyReport.class);
            assertThat(context.getBean(ReportHeading.class).title()).isEqualTo("東京支店 月報");
            assertThat(report.firstLine()).isEqualTo("東京支店 月報");
        });
    }

    @Configuration(proxyBeanMethods = false)
    static class FactoryConfig {
        @Bean
        FieldHeading heading() {
            return new FieldHeading();
        }
    }

    @Test
    void objectReturnedFromBeanMethodIsManaged() {
        new ApplicationContextRunner().withUserConfiguration(FactoryConfig.class)
                .withPropertyValues("report.branch=大阪支店").run(context -> {
                    var heading = context.getBean(FieldHeading.class);
                    assertThat(heading.initialTitle()).isEqualTo("null 月報");
                    assertThat(heading.currentTitle()).isEqualTo("大阪支店 月報");
                });
    }

    @Test
    void callerCanPassBranchWithoutSpring() {
        var report = new MonthlyReport(new ReportHeading("福岡支店"));
        assertThat(report.firstLine()).isEqualTo("福岡支店 月報");
        assertThatThrownBy(() -> new ReportHeading(" "))
                .isExactlyInstanceOf(IllegalArgumentException.class)
                .hasMessage("branch is required");
    }
}
