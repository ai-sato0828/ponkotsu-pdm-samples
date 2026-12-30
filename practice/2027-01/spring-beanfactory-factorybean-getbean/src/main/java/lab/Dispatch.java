package lab;

import org.springframework.stereotype.Service;

@Service("dispatch")
public class Dispatch {
    private final LabelPrinter printer;

    public Dispatch(LabelPrinter printer) {
        this.printer = printer;
    }

    public String labelFor(int shipment) {
        return printer.print(shipment);
    }
}
