package info.syachiku.profiles;

import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.Banner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.context.config.InactiveConfigDataAccessException;
import org.springframework.boot.context.config.InvalidConfigDataPropertyException;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.StandardEnvironment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProfileIncludeGroupTest {
    @Test
    void includeInApplicationProdFailsBeforeTheContextStarts() {
        var failure = assertThrows(InvalidConfigDataPropertyException.class, () -> {
            try (var context = start("invalid-profile-file", "prod")) {
                // Unexpected startup still closes the context.
            }
        });
        var name = failure.getProperty().getName().toString();
        var origin = failure.getProperty().getOrigin().toString();
        assertThat(name).isEqualTo("spring.profiles.include[0]");
        assertThat(origin).contains("application-prod.yml");
        System.out.printf("invalid-profile-file/prod | Exception: %s | Property: %s | Source: %s%n",
                failure.getClass().getSimpleName(), name, origin);
    }

    @Test
    void devDoesNotLoadApplicationProd() {
        assertStarted("invalid-profile-file", "dev", false, "dev");
    }

    @ParameterizedTest
    @ValueSource(strings = {"prod", "dev"})
    void includeInOnProfileDocumentPreventsTheContextFromStarting(String profile) {
        var failure = assertThrows(InactiveConfigDataAccessException.class, () -> {
            try (var context = start("invalid-on-profile", profile)) {
                // Unexpected startup still closes the context.
            }
        });
        var name = failure.getPropertyName();
        var origin = failure.getOrigin().toString();
        assertThat(name).isEqualTo("spring.profiles.include[0]");
        assertThat(origin).contains("application.yml");
        assertThat(failure.getPropertySource().getName()).contains("document #1");
        System.out.printf("invalid-on-profile/%s | Exception: %s | Property: %s | Source: %s%n",
                profile, failure.getClass().getSimpleName(), name, origin);
    }

    @Test
    void prodGroupEnablesMetricsForProd() {
        assertStarted("profile-group", "prod", true, "prod", "metrics");
    }

    @Test
    void prodGroupDoesNotEnableMetricsForDev() {
        assertStarted("profile-group", "dev", false, "dev");
    }

    @Test
    void commonIncludeEnablesMetricsForProd() {
        assertStarted("common-include", "prod", true, "metrics", "prod");
    }

    @Test
    void commonIncludeAlsoEnablesMetricsForDev() {
        assertStarted("common-include", "dev", true, "metrics", "dev");
    }

    private static void assertStarted(String fixture, String profile, boolean metricsBean,
                                      String... expectedProfiles) {
        try (var context = start(fixture, profile)) {
            var active = context.getEnvironment().getActiveProfiles();

            assertThat(active).containsExactly(expectedProfiles);
            assertThat(context.containsBean("metricsMarker")).isEqualTo(metricsBean);
            if (metricsBean) {
                assertThat(context.getBean("metricsMarker", String.class))
                        .isEqualTo("metrics enabled");
            }

            System.out.printf("%s/%s | Active: %s | metricsMarker: %s%n",
                    fixture, profile, Arrays.toString(active), metricsBean);
        }
    }

    private static ConfigurableApplicationContext start(String fixture, String profile) {
        var app = new SpringApplication(ProfileIncludeApplication.class);
        app.setWebApplicationType(WebApplicationType.NONE);
        app.setBannerMode(Banner.Mode.OFF);
        app.setLogStartupInfo(false);
        app.setRegisterShutdownHook(false);

        // Make the lab independent of profiles set in the user's shell.
        var environment = new StandardEnvironment();
        var sources = environment.getPropertySources();
        sources.remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        sources.remove(StandardEnvironment.SYSTEM_PROPERTIES_PROPERTY_SOURCE_NAME);
        app.setEnvironment(environment);

        // An explicit location isolates the YAML fixtures in this test only.
        return app.run(
                "--spring.config.location=classpath:/cases/" + fixture + "/",
                "--spring.profiles.active=" + profile,
                "--logging.level.root=OFF");
    }
}
