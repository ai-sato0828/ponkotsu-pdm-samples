package lab;

public class ShipmentBatch {
    private final ShipmentService service;

    public ShipmentBatch(ShipmentService service) {
        this.service = service;
    }

    public void execute(int id) {
        service.save(id);
    }
}
