package lab;

import lab.FormatSwitch.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class FormatSwitchTest {
    private final ApplicationContextRunner loose = new ApplicationContextRunner()
            .withUserConfiguration(Loose.class);
    private final ApplicationContextRunner explicit = new ApplicationContextRunner()
            .withUserConfiguration(Explicit.class, Report.class);

    @Test
    void defaultConditionDoesNotMatchAbsentKey() {
        loose.run(context -> {
            assertThat(context.getEnvironment().containsProperty("report.csv")).isFalse();
            assertThat(context).doesNotHaveBean(Formatter.class);
        });
    }

    @Test
    void defaultConditionDoesNotMatchFalse() {
        loose.withPropertyValues("report.csv=false").run(context -> {
            assertThat(context.getEnvironment().getProperty("report.csv")).isEqualTo("false");
            assertThat(context).doesNotHaveBean(Formatter.class);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"true", "tru", ""})
    void defaultConditionAcceptsOtherValues(String value) {
        loose.withPropertyValues("report.csv=" + value).run(context -> {
            assertThat(context.getEnvironment().getProperty("report.csv")).isEqualTo(value);
            assertThat(context).hasSingleBean(Formatter.class).hasBean("csv");
            assertThat(context.getBean(Formatter.class).line(42, 7)).isEqualTo("42,7");
        });
    }

    @Test
    void missingUsesText() {
        expectFormat("text", "商品42 在庫7");
    }

    @Test
    void falseUsesText() {
        expectFormat("text", "商品42 在庫7", "report.csv=false");
    }

    @Test
    void trueUsesCsv() {
        expectFormat("csv", "42,7", "report.csv=true");
    }

    private void expectFormat(String name, String expected, String... properties) {
        explicit.withPropertyValues(properties).run(context -> {
            assertThat(context).hasNotFailed().hasSingleBean(Formatter.class).hasBean(name);
            assertThat(context.getBean(Report.class).print()).isEqualTo(expected);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"tru", ""})
    void invalidValueLeavesReportWithoutFormatter(String value) {
        explicit.withPropertyValues("report.csv=" + value).run(context -> {
            assertThat(context).hasFailed();
            var error = context.getStartupFailure();
            assertThat(error).hasRootCauseExactlyInstanceOf(NoSuchBeanDefinitionException.class);
            assertThat(error).hasStackTraceContaining(Formatter.class.getName());
        });
    }
}
