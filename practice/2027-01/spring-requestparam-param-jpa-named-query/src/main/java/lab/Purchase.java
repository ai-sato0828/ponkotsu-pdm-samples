package lab;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "purchase_orders")
public class Purchase {
    @Id
    private Long id;
    private String customerCode;

    protected Purchase() {}

    public Purchase(long id, String customerCode) {
        this.id = id;
        this.customerCode = customerCode;
    }
}
