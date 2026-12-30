package example;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Product {
    @Id
    private Long id;
    private String code;

    protected Product() {}

    public Product(Long id, String code) {
        this.id = id;
        this.code = code;
    }

    public long id() {
        return id;
    }
}
