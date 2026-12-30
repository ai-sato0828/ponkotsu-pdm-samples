package example;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class ProductRepositoryTest {
    @Autowired ProductRepository repository;
    @Autowired EntityManager em;

    private ProductSearch search;

    @BeforeEach
    void insertCodes() {
        search = new ProductSearch(repository);
        em.persist(new Product(1L, "A_01"));
        em.persist(new Product(2L, "AX01"));
        em.persist(new Product(3L, "A%01"));
        em.persist(new Product(4L, "A!01"));
        em.persist(new Product(5L, "A!%01"));
        em.persist(new Product(6L, "A01"));
        em.persist(new Product(7L, ""));
        em.persist(new Product(8L, null));
        em.flush();
        em.clear();
    }

    @Test
    void percentIncludesEvenAnEmptyCodeInTheRawPattern() {
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L), ids(repository.rawLike("%")));
        checkLiteral("%", List.of(3L, 5L));
    }

    @Test
    void underscoreMatchesOneCharacterButNotAnEmptyCode() {
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L, 6L), ids(repository.rawLike("_")));
        checkLiteral("_", List.of(1L));
    }

    @Test
    void embeddedUnderscoreMustNotAdmitAnotherCharacter() {
        assertEquals(List.of(1L, 2L, 3L, 4L), ids(repository.rawLike("A_01")));
        checkLiteral("A_01", List.of(1L));
    }

    @Test
    void escapeTheEscapeCharacterAsWell() {
        checkLiteral("!", List.of(4L, 5L));
        checkLiteral("!%", List.of(5L));
    }

    @Test
    void ordinaryTermsAndNoMatches() {
        checkLiteral("X0", List.of(2L));
        checkLiteral("ZZ", List.of());
    }

    @Test
    void emptyTermIsASeparateBusinessDecision() {
        assertEquals(List.of(1L, 2L, 3L, 4L, 5L, 6L, 7L),
                ids(repository.findByCodeContainsOrderByIdAsc("")));
        var error = assertThrows(IllegalArgumentException.class, () -> search.literalSearch(""));
        assertEquals("検索語を入力してください", error.getMessage());
        assertThrows(IllegalArgumentException.class, () -> search.literalSearch(null));
    }

    private void checkLiteral(String word, List<Long> expected) {
        assertEquals(expected, ids(repository.findByCodeContainsOrderByIdAsc(word)));
        assertEquals(expected, ids(search.literalSearch(word)));
    }

    private List<Long> ids(List<Product> products) {
        return products.stream().map(Product::id).toList();
    }
}
