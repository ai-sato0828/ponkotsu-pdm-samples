package example.logging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LoggerLevelsProbe {
    public static void main(String[] args) {
        try (var context = SpringApplication.run(LoggerLevelsProbe.class, args)) {
            Logger order = LoggerFactory.getLogger(OrderAudit.class);
            Logger health = LoggerFactory.getLogger(HealthAudit.class);
            Logger lowercaseOrder = LoggerFactory.getLogger("example.logging.orderaudit");
            System.out.printf("PROBE orderDebug=%s healthDebug=%s lowercaseOrderDebug=%s%n",
                    order.isDebugEnabled(), health.isDebugEnabled(), lowercaseOrder.isDebugEnabled());
            order.debug("PROBE_ORDER_DEBUG");
            health.debug("PROBE_HEALTH_DEBUG");
        }
    }
}

final class OrderAudit {}

final class HealthAudit {}
