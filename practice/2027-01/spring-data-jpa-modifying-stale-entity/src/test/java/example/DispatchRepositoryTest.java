package example;

import jakarta.persistence.EntityManager;
import jakarta.persistence.FlushModeType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class DispatchRepositoryTest {
    @Autowired DispatchRepository repository;
    @Autowired EntityManager em;
    @Autowired JdbcTemplate jdbc;

    @BeforeEach
    void insertRows() {
        em.persist(new DispatchTask(1L, "READY", "A"));
        em.persist(new DispatchTask(2L, "READY", "B"));
        em.persist(new DispatchTask(3L, "DRAFT", "before"));
        em.flush();
        em.clear();
    }

    @Test
    void databaseChangesWhileTheManagedEntityStaysOld() {
        DispatchTask old = task(1L);
        assertEquals(2, repository.markSent());
        String status = jdbc.queryForObject(
                "select status from dispatch_task where id = 1", String.class);
        assertEquals("SENT", status);
        assertSame(old, task(1L));
        assertEquals("READY", old.status());
        assertEquals("SENT", task(2L).status());
        assertEquals(0, repository.markSent());
    }

    @Test
    void clearDetachesTheOldObjectsButDoesNotRewriteThem() {
        DispatchTask old = task(1L);
        DispatchTask draft = task(3L);
        assertEquals(2, repository.markSentAndClear());
        assertFalse(em.contains(old));
        assertFalse(em.contains(draft));
        DispatchTask current = task(1L);
        assertNotSame(old, current);
        assertEquals("READY", old.status());
        assertEquals("SENT", current.status());
        assertEquals("DRAFT", task(3L).status());
    }

    @Test
    void refreshReadsOneTaskWithoutDetachingTheOther() {
        DispatchTask old = task(1L);
        DispatchTask draft = task(3L);
        assertEquals(2, repository.markSent());
        em.refresh(old);
        assertEquals("SENT", old.status());
        assertSame(old, task(1L));
        assertTrue(em.contains(draft));
    }

    @Test
    void autoFlushCanWriteThePendingMemoBeforeTheQuery() {
        assertEquals(FlushModeType.AUTO, em.getFlushMode());
        task(3L).changeMemo("after");
        assertEquals(2, repository.markSentAndClear());
        assertEquals("after", task(3L).memo());
    }

    @Test
    void clearWithoutPriorFlushLosesTheMemoInThisCommitModeExample() {
        em.setFlushMode(FlushModeType.COMMIT);
        DispatchTask draft = task(3L);
        draft.changeMemo("after");
        assertEquals(2, repository.markSentAndClear());
        assertFalse(em.contains(draft));
        assertEquals("after", draft.memo());
        assertEquals("before", task(3L).memo());
    }

    @Test
    void flushBeforeTheUpdatePreservesTheMemo() {
        em.setFlushMode(FlushModeType.COMMIT);
        task(3L).changeMemo("after");
        assertEquals(2, repository.flushMarkSentAndClear());
        assertEquals("after", task(3L).memo());
        assertEquals("SENT", task(1L).status());
    }

    private DispatchTask task(long id) {
        return repository.findById(id).orElseThrow();
    }
}
