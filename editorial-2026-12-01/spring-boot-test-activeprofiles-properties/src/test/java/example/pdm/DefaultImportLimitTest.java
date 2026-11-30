package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DefaultImportLimitTest {
    @Autowired
    Environment env;

    @Test
    void testResourceDoesNotActivateItsOwnProfile() {
        assertThat(env.getActiveProfiles()).doesNotContain("test");
        assertThat(env.getRequiredProperty("demo.import.limit", Integer.class)).isEqualTo(100);
    }
}
