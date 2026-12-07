package info.syachiku.pageablefilter;

import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(showSql = false)
@Import({OrderQueries.class, OrderPaginationTest.SqlTestConfig.class})
class OrderPaginationTest {
    @Autowired OrderRepository orders;
    @Autowired OrderQueries queries;
    @Autowired TestEntityManager entityManager;
    @Autowired SqlCapture sql;

    @BeforeEach
    void seedOrders() {
        orders.saveAllAndFlush(List.of(
                new PurchaseOrder(1, OrderStatus.CANCELED),
                new PurchaseOrder(2, OrderStatus.CANCELED),
                new PurchaseOrder(3, OrderStatus.OPEN),
                new PurchaseOrder(4, OrderStatus.OPEN)));
        entityManager.clear();
        sql.clear();
    }

    @Test
    void afterPagingFilterReturnsAnEmptyFirstPageEvenThoughTheSecondHasOrders() {
        var first = queries.filterAfterPaging(page(0, 2));
        var second = queries.filterAfterPaging(page(1, 2));

        assertPage("after-filter", first, List.of(), 4, 2, true);
        assertPage("after-filter", second, List.of(3L, 4L), 4, 2, false);
        assertThat(sql.selects()).hasSize(4).noneMatch(s -> s.contains(" where "));
        printSql("after-filter");
    }

    @Test
    void findingOpenOrdersFiltersBothPageContentAndCount() {
        var first = queries.findOpenOrders(page(0, 2));

        assertPage("db-filter", first, List.of(3L, 4L), 2, 1, false);
        assertThat(sql.selects()).hasSize(2);
        assertThat(sql.counts()).hasSize(1);
        assertThat(sql.selects()).allSatisfy(statement -> {
            assertThat(statement).contains(" where ");
            assertThat(statement).matches(".*\\.status\\s*=\\s*\\?.*");
        });
        printSql("db-filter");
    }

    @Test
    void noOpenOrdersReturnsZeroTotalEvenThoughCanceledOrdersExist() {
        orders.deleteAllInBatch();
        orders.saveAllAndFlush(List.of(
                new PurchaseOrder(1, OrderStatus.CANCELED),
                new PurchaseOrder(2, OrderStatus.CANCELED)));
        entityManager.clear();
        sql.clear();

        var first = queries.findOpenOrders(page(0, 2));

        assertPage("zero-open", first, List.of(), 0, 0, false);
        printSql("zero-open");
    }

    @Test
    void aShortFirstPageCanInferTheTotalWithoutRunningACountQuery() {
        var first = queries.findOpenOrders(page(0, 3));

        assertPage("short-first", first, List.of(3L, 4L), 2, 1, false);
        assertThat(sql.selects()).hasSize(1);
        assertThat(sql.counts()).isEmpty();
        printSql("short-first");
    }

    private static PageRequest page(int index, int size) {
        return PageRequest.of(index, size, Sort.by("id").ascending());
    }

    private static void assertPage(String check, Page<PurchaseOrder> page,
                                   List<Long> expectedIds, long expectedTotal,
                                   int expectedPages, boolean expectedHasNext) {
        var ids = page.getContent().stream().map(PurchaseOrder::getId).toList();
        assertThat(ids).isEqualTo(expectedIds);
        assertThat(page.getTotalElements()).isEqualTo(expectedTotal);
        assertThat(page.getTotalPages()).isEqualTo(expectedPages);
        assertThat(page.hasNext()).isEqualTo(expectedHasNext);
        System.out.printf("RESULT %s page=%d size=%d ids=%s total=%d pages=%d hasNext=%s%n",
                check, page.getNumber(), page.getSize(), ids, page.getTotalElements(),
                page.getTotalPages(), page.hasNext());
    }

    private void printSql(String check) {
        sql.selects().forEach(statement -> System.out.printf("SQL %s %s%n", check, statement));
    }

    @TestConfiguration(proxyBeanMethods = false)
    static class SqlTestConfig {
        @Bean SqlCapture captureSql() {
            return new SqlCapture();
        }

        @Bean HibernatePropertiesCustomizer inspectSql(SqlCapture capture) {
            return settings -> settings.put("hibernate.session_factory.statement_inspector", capture);
        }
    }

    static class SqlCapture implements StatementInspector {
        private final List<String> statements = new ArrayList<>();

        @Override
        public String inspect(String statement) {
            var normalized = statement.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").strip();
            if (normalized.startsWith("select ") && normalized.contains(" from purchase_orders ")) {
                statements.add(normalized);
            }
            return statement;
        }

        List<String> selects() {
            return List.copyOf(statements);
        }

        List<String> counts() {
            return statements.stream().filter(s -> s.startsWith("select count(")).toList();
        }

        void clear() {
            statements.clear();
        }
    }
}
