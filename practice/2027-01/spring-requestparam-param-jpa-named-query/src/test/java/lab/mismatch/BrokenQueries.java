package lab.mismatch;

import java.util.List;

import lab.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 意図的な不一致。失敗を再現するテストだけで登録する。
public interface BrokenQueries extends JpaRepository<Purchase, Long> {
    @Query("select p.id from Purchase p where p.customerCode = :customerCode order by p.id")
    List<Long> orderIds(@Param("code") String key);
}
