package lab;

import org.springframework.beans.factory.FactoryBean;
import org.springframework.stereotype.Component;

@Component("labelPrinter")
public class LabelFactory implements FactoryBean<LabelPrinter> {
    private final LabelPrinter printer = new LabelPrinter("EAST");

    @Override
    public LabelPrinter getObject() {
        return printer;
    }

    @Override
    public Class<?> getObjectType() {
        return LabelPrinter.class;
    }
}
