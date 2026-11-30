package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = "demo.import.limit=5")
class PinnedImportLimitTest {
    @Autowired
    Environment env;

    @Test
    void pinsTheValueRequiredByThisTest() {
        assertThat(env.getRequiredProperty("demo.import.limit", Integer.class)).isEqualTo(5);
    }
}
