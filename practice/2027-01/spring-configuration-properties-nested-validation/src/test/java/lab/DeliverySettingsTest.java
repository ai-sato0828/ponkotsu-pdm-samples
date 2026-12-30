package lab;

import lab.DeliverySettings.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.context.properties.bind.validation.BindValidationException;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.validation.FieldError;

import static org.assertj.core.api.Assertions.assertThat;

class DeliverySettingsTest {
    @EnableConfigurationProperties(PresenceOnly.class)
    static class PresenceConfig {}

    @EnableConfigurationProperties(ContentsOnly.class)
    static class ContentsConfig {}

    @EnableConfigurationProperties(Required.class)
    static class RequiredConfig {}

    @EnableConfigurationProperties(CreateChild.class)
    static class CreateConfig {}

    private ApplicationContextRunner start(Class<?> config, String... properties) {
        return new ApplicationContextRunner()
                .withUserConfiguration(config)
                .withPropertyValues(properties);
    }

    @Test
    void presenceAloneAcceptsZero() {
        start(PresenceConfig.class, "delivery.retry.attempts=0").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(PresenceOnly.class).retry().attempts()).isZero();
        });
    }

    @Test
    void cascadeAloneAcceptsMissingChild() {
        start(ContentsConfig.class).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(ContentsOnly.class).retry()).isNull();
        });
    }

    @Test
    void missingChildFailsOnReference() {
        checkFailure(start(RequiredConfig.class), "retry", "NotNull", null);
    }

    @Test
    void nameAloneFailsOnAttempts() {
        checkFailure(start(RequiredConfig.class, "delivery.retry.name=night"),
                "retry.attempts", "NotNull", null);
    }

    @Test
    void zeroFailsMinimum() {
        checkFailure(start(RequiredConfig.class, "delivery.retry.attempts=0"),
                "retry.attempts", "Min", 0);
    }

    @Test
    void oneAttemptStarts() {
        start(RequiredConfig.class, "delivery.retry.attempts=1").run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context.getBean(Required.class).retry().attempts()).isEqualTo(1);
        });
    }

    @Test
    void defaultValueCreatesChildButNotTheNumber() {
        checkFailure(start(CreateConfig.class), "retry.attempts", "NotNull", null);
    }

    private void checkFailure(ApplicationContextRunner runner, String path,
                              String code, Integer rejectedValue) {
        runner.run(context -> {
            assertThat(context).hasFailed();
            Throwable cause = context.getStartupFailure();
            while (cause.getCause() != null) {
                cause = cause.getCause();
            }
            assertThat(cause).isInstanceOf(BindValidationException.class);
            var errors = ((BindValidationException) cause).getValidationErrors();
            assertThat(errors.getName().toString()).isEqualTo("delivery");
            assertThat(errors.getAllErrors()).singleElement().satisfies(error -> {
                assertThat(error).isInstanceOf(FieldError.class);
                var field = (FieldError) error;
                assertThat(field.getField()).isEqualTo(path);
                assertThat(field.getCode()).isEqualTo(code);
                assertThat(field.getRejectedValue()).isEqualTo(rejectedValue);
            });
        });
    }
}
