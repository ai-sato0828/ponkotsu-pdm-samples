package lab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.BeanIsNotAFactoryException;
import org.springframework.beans.factory.BeanNotOfRequiredTypeException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;

class FactoryLookupTest {
    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(LabelFactory.class, Dispatch.class);
    private final BeanFactory beans = context;

    @AfterEach
    void close() {
        context.close();
    }

    @Test
    void nameReturnsPrinter() {
        var printer = beans.getBean("labelPrinter", LabelPrinter.class);
        assertThat(printer.print(42)).isEqualTo("EAST-42");
        assertThat(beans.getBean("labelPrinter")).isSameAs(printer);
    }

    @Test
    void ampersandReturnsFactory() {
        var factory = beans.getBean("&labelPrinter", LabelFactory.class);
        assertThat(factory.getObjectType()).isEqualTo(LabelPrinter.class);
        assertThat(factory.getObject()).isSameAs(beans.getBean("labelPrinter"));
        assertThat(factory.isSingleton()).isTrue();
    }

    @Test
    void requestingFactoryByPlainNameFails() {
        var error = assertThrowsExactly(BeanNotOfRequiredTypeException.class,
                () -> beans.getBean("labelPrinter", LabelFactory.class));
        assertThat(error.getActualType()).isEqualTo(LabelPrinter.class);
        assertThat(error.getRequiredType()).isEqualTo(LabelFactory.class);
    }

    @Test
    void ampersandOnOrdinaryBeanFails() {
        var error = assertThrowsExactly(BeanIsNotAFactoryException.class,
                () -> beans.getBean("&dispatch"));
        assertThat(error.getActualType()).isEqualTo(Dispatch.class);
        assertThat(error.getBeanName()).isEqualTo("dispatch");
    }

    @Test
    void serviceUsesPrinterWithoutLookup() {
        var dispatch = beans.getBean("dispatch", Dispatch.class);
        assertThat(dispatch.labelFor(42)).isEqualTo("EAST-42");
        assertThat(dispatch.labelFor(43)).isEqualTo("EAST-43");
    }
}
