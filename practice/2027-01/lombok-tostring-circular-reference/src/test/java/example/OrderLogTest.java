package example;

import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static example.OrderLog.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderLogTest {
    @Test
    void oneWayReferenceEndsAtNull() {
        Order order = new Order();
        Line line = new Line();
        order.lines.add(line);
        assertEquals("OrderLog.Line(id=7, order=null)", line.toString());
        assertEquals("OrderLog.Order(id=42, lines=[OrderLog.Line(id=7, order=null)])",
                order.toString());
    }

    public static class CycleProbe {
        public static void main(String[] args) {
            Order order = new Order();
            Line line = new Line();
            order.lines.add(line);
            line.order = order;
            try {
                order.toString();
            } catch (StackOverflowError expected) {
                System.out.print("StackOverflowError");
            }
        }
    }

    @Test
    void cycleOverflowsOnlyInChildJvm() throws Exception {
        String executable = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = classes(OrderLog.class) + File.pathSeparator + classes(CycleProbe.class);
        Process child = new ProcessBuilder(executable, "-Xss512k", "-cp", classpath,
                CycleProbe.class.getName()).redirectError(ProcessBuilder.Redirect.INHERIT).start();
        try {
            assertTrue(child.waitFor(15, TimeUnit.SECONDS), "再現用プロセスが終了していません");
            assertEquals(0, child.exitValue());
            assertEquals("StackOverflowError",
                    new String(child.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.US_ASCII));
        } finally {
            if (child.isAlive()) {
                child.destroyForcibly();
            }
        }
    }

    private static String classes(Class<?> type) throws Exception {
        return Path.of(type.getProtectionDomain().getCodeSource().getLocation().toURI()).toString();
    }

    @Test
    void excludeBreaksCycleButLeavesMemo() {
        ShortOrder order = new ShortOrder();
        ShortLine line = new ShortLine();
        order.lines.add(line);
        line.order = order;
        assertSame(order, line.order);
        assertEquals("OrderLog.ShortLine(id=7, memo=sample-note)", line.toString());
        assertTrue(order.toString().contains("memo=sample-note"));
    }

    @Test
    void explicitFieldsOmitMemoAndPreserveBothReferences() {
        OrderSummary order = new OrderSummary();
        LineSummary line = new LineSummary();
        assertEquals("OrderLog.OrderSummary(id=42, lineCount=0)", order.toString());
        order.lines.add(line);
        line.order = order;
        assertSame(order, line.order);
        assertSame(line, order.lines.get(0));
        assertEquals("OrderLog.OrderSummary(id=42, lineCount=1)", order.toString());
        assertEquals("OrderLog.LineSummary(id=7)", line.toString());
    }
}
