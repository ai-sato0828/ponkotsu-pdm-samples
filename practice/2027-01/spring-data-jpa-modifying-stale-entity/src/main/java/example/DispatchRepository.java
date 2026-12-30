package example;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

public interface DispatchRepository extends JpaRepository<DispatchTask, Long> {
    String MARK_SENT = "update DispatchTask t set t.status = 'SENT' where t.status = 'READY'";

    @Transactional
    @Modifying
    @Query(MARK_SENT)
    int markSent();

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query(MARK_SENT)
    int markSentAndClear();

    @Transactional
    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(MARK_SENT)
    int flushMarkSentAndClear();
}
