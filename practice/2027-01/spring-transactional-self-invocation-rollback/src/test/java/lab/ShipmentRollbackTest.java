package lab;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.*;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ShipmentRollbackTest {
    static class Probe implements ShipmentService.AfterInsert {
        boolean fail;
        Boolean active;

        public void run() {
            active = TransactionSynchronizationManager.isActualTransactionActive();
            if (fail) {
                throw new IllegalStateException("history unavailable");
            }
        }
    }

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    @Import({ShipmentService.class, ShipmentBatch.class, Probe.class})
    static class Config {
        @Bean(destroyMethod = "shutdown")
        EmbeddedDatabase database() {
            return new EmbeddedDatabaseBuilder().generateUniqueName(true)
                    .setType(EmbeddedDatabaseType.H2).build();
        }

        @Bean
        JdbcTemplate jdbc(EmbeddedDatabase db) {
            return new JdbcTemplate(db);
        }

        @Bean
        DataSourceTransactionManager transactionManager(EmbeddedDatabase db) {
            return new DataSourceTransactionManager(db);
        }
    }

    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(Config.class);
    private final JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
    private final ShipmentService service = context.getBean(ShipmentService.class);
    private final ShipmentBatch batch = context.getBean(ShipmentBatch.class);
    private final Probe probe = context.getBean(Probe.class);

    @BeforeEach
    void schema() {
        jdbc.execute("create table shipment(id int primary key)");
        jdbc.execute("create table shipment_history(shipment_id int primary key)");
        assertCounts(0, 0);
    }

    @AfterEach
    void close() {
        context.close();
    }

    private void assertCounts(int shipments, int history) {
        assertThat(TransactionSynchronizationManager.isActualTransactionActive()).isFalse();
        assertThat(jdbc.queryForObject("select count(*) from shipment where id = 42",
                Integer.class)).isEqualTo(shipments);
        assertThat(jdbc.queryForObject("select count(*) from shipment_history where shipment_id = 42",
                Integer.class)).isEqualTo(history);
    }

    private void failAfterInsert(Runnable call) {
        probe.fail = true;
        assertThatThrownBy(call::run).isExactlyInstanceOf(IllegalStateException.class)
                .hasMessage("history unavailable");
    }

    @Test
    void selfInvocationLeavesShipment() {
        failAfterInsert(() -> service.runWithoutBoundary(42));
        assertThat(probe.active).isFalse();
        assertCounts(1, 0);
    }

    @Test
    void separateBeanRollsBack() {
        failAfterInsert(() -> batch.execute(42));
        assertThat(probe.active).isTrue();
        assertCounts(0, 0);
    }

    @Test
    void transactionOnOuterMethodAlsoRollsBack() {
        failAfterInsert(() -> service.runAsOne(42));
        assertThat(probe.active).isTrue();
        assertCounts(0, 0);
    }

    @Test
    void separateBeanCommitsBothRows() {
        batch.execute(42);
        assertThat(probe.active).isTrue();
        assertCounts(1, 1);
    }
}
