package lab;

public record LabelPrinter(String depot) {
    public String print(int shipment) {
        return depot + "-" + shipment;
    }
}
