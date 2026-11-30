package example;

import java.util.List;
import java.util.UUID;
import javax.sql.DataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderEventsTest {
    private final AnnotationConfigApplicationContext context =
            new AnnotationConfigApplicationContext(Config.class);
    private final OrderEvents events = context.getBean(OrderEvents.class);
    private final JdbcTemplate jdbc = new JdbcTemplate(context.getBean(DataSource.class));
    private final TransactionTemplate transactions =
            new TransactionTemplate(context.getBean(DataSourceTransactionManager.class));

    @Test
    void eventAppearsOnlyAfterCommit() {
        jdbc.execute("create table orders(order_id bigint primary key)");
        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into orders values (?)", 11);
            context.publishEvent(new OrderEvents.OrderCreated(11));
            assertEquals(List.of(11L), events.immediately());
            assertEquals(List.of(), events.afterCommit());
        });
        assertEquals(List.of(11L), events.afterCommit());
        assertEquals(1, orderCount());
    }

    @Test
    void rollingBackDoesNotSendAfterCommitNotification() {
        jdbc.execute("create table orders(order_id bigint primary key)");
        transactions.executeWithoutResult(status -> {
            jdbc.update("insert into orders values (?)", 12);
            context.publishEvent(new OrderEvents.OrderCreated(12));
            status.setRollbackOnly();
        });
        assertEquals(List.of(12L), events.immediately());
        assertEquals(List.of(), events.afterCommit());
        assertEquals(0, orderCount());
    }

    @Test
    void eventOutsideTransactionDoesNotUseAfterCommitHandler() {
        jdbc.execute("create table orders(order_id bigint primary key)");
        context.publishEvent(new OrderEvents.OrderCreated(13));
        assertEquals(List.of(13L), events.immediately());
        assertEquals(List.of(), events.afterCommit());
        assertEquals(0, orderCount());
    }

    private int orderCount() {
        return jdbc.queryForObject("select count(*) from orders", Integer.class);
    }

    @AfterEach
    void closesContext() {
        context.close();
    }

    @Configuration
    @EnableTransactionManagement
    static class Config {
        @Bean(destroyMethod = "shutdown")
        EmbeddedDatabase dataSource() {
            return new EmbeddedDatabaseBuilder()
                    .setName("orders-" + UUID.randomUUID())
                    .setType(EmbeddedDatabaseType.H2)
                    .build();
        }

        @Bean
        DataSourceTransactionManager transactionManager(DataSource source) {
            return new DataSourceTransactionManager(source);
        }

        @Bean
        OrderEvents orderEvents() {
            return new OrderEvents();
        }
    }
}
