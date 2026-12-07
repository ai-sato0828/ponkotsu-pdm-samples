package example.pdm.jpa;

import org.springframework.stereotype.Service;

@Service
public class OrderSummaryService {

    private final PurchaseOrderRepository repository;

    public OrderSummaryService(PurchaseOrderRepository repository) {
        this.repository = repository;
    }

    public long countOrders() {
        return repository.count();
    }
}
