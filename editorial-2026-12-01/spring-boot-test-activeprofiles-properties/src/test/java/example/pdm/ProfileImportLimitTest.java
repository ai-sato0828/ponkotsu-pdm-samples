package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ProfileImportLimitTest {
    @Autowired
    Environment env;

    @Test
    void usesTestFileUnlessHigherPriorityEnvironmentValueExists() {
        String injected = System.getenv("DEMO_IMPORT_LIMIT");
        int expected = injected == null ? 5 : Integer.parseInt(injected);
        assertThat(env.getActiveProfiles()).contains("test");
        assertThat(env.getRequiredProperty("demo.import.limit", Integer.class)).isEqualTo(expected);
    }
}
