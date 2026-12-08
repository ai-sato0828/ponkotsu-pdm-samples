package info.syachiku.example.quote;

import java.lang.management.ManagementFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class QuoteServiceTest {
    @BeforeAll
    static void showTestJvmMode() {
        var vmArguments = ManagementFactory.getRuntimeMXBean().getInputArguments();
        boolean startupAgent = vmArguments.stream().anyMatch(argument ->
                argument.startsWith("-javaagent:") && argument.contains("mockito-core-"));
        boolean dynamicLoadingDisabled = vmArguments.contains("-XX:-EnableDynamicAgentLoading");
        System.out.printf("TEST_JVM startupMockitoAgent=%s dynamicLoadingDisabled=%s%n",
                startupAgent, dynamicLoadingDisabled);
    }

    @Test
    void addsShippingFeeFromRealPolicy() {
        var service = new QuoteService(new ShippingFeePolicy());

        assertEquals(2_600, service.totalFor(2_000));
    }

    @Test
    void addsShippingFeeReturnedByPolicy() {
        var policy = mock(ShippingFeePolicy.class);
        when(policy.feeFor(2_000)).thenReturn(450);
        var service = new QuoteService(policy);

        assertEquals(2_450, service.totalFor(2_000));
    }
}
