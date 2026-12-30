package lab.store;

import java.util.List;

import lab.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OrderQueries extends JpaRepository<Purchase, Long> {
    @Query("select p.id from Purchase p where p.customerCode = :customerCode order by p.id")
    List<Long> orderIds(@Param("customerCode") String key);
}
