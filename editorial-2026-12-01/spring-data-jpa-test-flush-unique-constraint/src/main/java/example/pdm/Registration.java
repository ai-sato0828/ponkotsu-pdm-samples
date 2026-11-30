package example.pdm;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "registrations",
        uniqueConstraints = @UniqueConstraint(name = "uk_registrations_code", columnNames = "request_code"))
class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @Column(name = "request_code", nullable = false)
    private String requestCode;

    protected Registration() {
    }

    Registration(String requestCode) {
        this.requestCode = requestCode;
    }

    Long id() {
        return id;
    }
}
