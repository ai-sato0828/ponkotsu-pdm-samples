package info.syachiku.placeholder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.context.config.ConfigDataResourceNotFoundException;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.util.PlaceholderResolutionException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReceiverConfigurationTest {
    @TempDir
    Path configDirectory;

    @Test
    void missingMandatoryFileStopsBeforeCreatingTheBean() throws IOException {
        Path config = createConfig(false);
        ConfigDataResourceNotFoundException failure =
                assertThrows(ConfigDataResourceNotFoundException.class, () -> startAndClose(config));
        assertThat(failure.getMessage()).contains("receiver.properties");
        System.out.println("RESULT mandatory-missing: " + failure.getClass().getSimpleName());
    }

    @Test
    void optionalMissingFileStillLeavesTheRequiredPlaceholderUnresolved() throws IOException {
        Path config = createConfig(true);
        PlaceholderResolutionException missing = missingReceiver(config);
        System.out.println("RESULT optional-missing: " + missing.getClass().getSimpleName()
                + " " + missing.getPlaceholder());
    }

    @Test
    void presentFileWithTheWrongKeyLeavesTheSamePlaceholderUnresolved() throws IOException {
        Path config = createConfig(false);
        Files.writeString(configDirectory.resolve("receiver.properties"), "demo.order.receiver=batch-A\n");
        PlaceholderResolutionException missing = missingReceiver(config);
        System.out.println("RESULT wrong-key: " + missing.getClass().getSimpleName()
                + " " + missing.getPlaceholder());
    }

    @Test
    void sameFileWithTheCorrectKeySuppliesTheBeanValue() throws IOException {
        Path config = createConfig(false);
        Files.writeString(configDirectory.resolve("receiver.properties"), "demo.orders.receiver=batch-A\n");
        try (ConfigurableApplicationContext context = start(config)) {
            String receiver = context.getBean(ReceiverConfiguration.OrderReceiver.class).name();
            assertThat(receiver).isEqualTo("batch-A");
            System.out.println("RESULT correct-key: " + receiver);
        }
    }

    private PlaceholderResolutionException missingReceiver(Path config) {
        BeanCreationException failure = assertThrows(BeanCreationException.class, () -> startAndClose(config));
        assertThat(failure.getBeanName()).isEqualTo("orderReceiver");
        assertThat(failure.getMostSpecificCause()).isInstanceOf(PlaceholderResolutionException.class);
        PlaceholderResolutionException cause = (PlaceholderResolutionException) failure.getMostSpecificCause();
        assertThat(cause.getPlaceholder()).isEqualTo("demo.orders.receiver");
        assertThat(cause.getMessage()).contains("Could not resolve placeholder 'demo.orders.receiver'");
        return cause;
    }

    private void startAndClose(Path config) {
        try (ConfigurableApplicationContext context = start(config)) {
            assertThat(context.isActive()).isTrue();
        }
    }

    private Path createConfig(boolean optional) throws IOException {
        Path applicationConfig = configDirectory.resolve("application.properties");
        return Files.writeString(applicationConfig,
                "spring.config.import=" + (optional ? "optional:" : "") + "receiver.properties\n");
    }

    private ConfigurableApplicationContext start(Path config) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        SpringApplication application = new SpringApplication(ReceiverConfiguration.class);
        application.setEnvironment(environment);
        application.setWebApplicationType(WebApplicationType.NONE);
        application.setBannerMode(Banner.Mode.OFF);
        application.setLogStartupInfo(false);
        return application.run("--spring.config.location=" + config.toUri(), "--logging.level.root=OFF");
    }
}
