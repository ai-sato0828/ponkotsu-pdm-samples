package example.pdm.jpa;

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;

import jakarta.persistence.EntityManager;
import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PurchaseOrderRepositoryTest {

    @Autowired
    private PurchaseOrderRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ApplicationContext context;

    @Test
    void readsOrderBackFromEmbeddedDatabaseAfterClearingPersistenceContext() throws Exception {
        try (var connection = dataSource.getConnection()) {
            assertThat(connection.getMetaData().getURL()).startsWith("jdbc:h2:mem:");
        }

        PurchaseOrder saved = repository.save(new PurchaseOrder("A101", 3));
        Long id = saved.getId();
        assertThat(id).isNotNull();

        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.contains(saved)).isFalse();
        PurchaseOrder reloaded = repository.findById(id).orElseThrow();
        assertThat(reloaded).isNotSameAs(saved);
        assertThat(reloaded.getOrderNumber()).isEqualTo("A101");
        assertThat(reloaded.getQuantity()).isEqualTo(3);
    }

    @Test
    void doesNotLoadRegularServiceInJpaSlice() {
        assertThat(context.getBeansOfType(OrderSummaryService.class)).isEmpty();
    }
}
