package example.pdm;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(ShippingConfiguration.class)
class StrictTypoSpec {
    @MockitoBean(name = "shipingRates", enforceOverride = true)
    ShippingRates mock;

    @Test
    void theContextFailsBeforeThisMethodRuns() {
        throw new AssertionError("Expected bean lookup to fail before test execution");
    }
}
