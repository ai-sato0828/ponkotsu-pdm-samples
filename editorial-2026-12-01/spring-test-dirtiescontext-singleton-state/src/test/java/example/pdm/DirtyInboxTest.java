package example.pdm;

import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.annotation.DirtiesContext;
import static org.assertj.core.api.Assertions.assertThat;

@SpringJUnitConfig(classes = {InboxConfiguration.class, DirtyInboxTest.Scope.class})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DirtyInboxTest {
    // Distinct configuration keys keep the three independent demonstrations isolated.
    @org.springframework.context.annotation.Configuration
    static class Scope {
    }

    private static ShipmentInbox firstInbox;

    @Autowired
    ShipmentInbox inbox;

    @Test
    @Order(1)
    @DirtiesContext
    void submitsAnOrder() {
        firstInbox = inbox;
        inbox.submit("ORD-101");
        assertThat(inbox.snapshot()).containsExactly("ORD-101");
    }

    @Test
    @Order(2)
    void checksTheNextTestsStartingState() {
        assertThat(inbox.snapshot()).isEmpty();
        assertThat(inbox).isNotSameAs(firstInbox);
    }
}
