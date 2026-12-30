package lab;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

public class ShipmentService {
    public interface AfterInsert {
        void run();
    }

    private final JdbcTemplate jdbc;
    private final AfterInsert afterInsert;

    public ShipmentService(JdbcTemplate jdbc, AfterInsert afterInsert) {
        this.jdbc = jdbc;
        this.afterInsert = afterInsert;
    }

    public void runWithoutBoundary(int id) {
        this.save(id);
    }

    @Transactional
    public void save(int id) {
        jdbc.update("insert into shipment(id) values (?)", id);
        afterInsert.run();
        jdbc.update("insert into shipment_history(shipment_id) values (?)", id);
    }

    @Transactional
    public void runAsOne(int id) {
        this.save(id);
    }
}
