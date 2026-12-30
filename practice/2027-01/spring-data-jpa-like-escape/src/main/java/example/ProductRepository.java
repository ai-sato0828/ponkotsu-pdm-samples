package example;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("""
            select p from Product p
            where p.code like concat('%', :word, '%')
            order by p.id
            """)
    List<Product> rawLike(@Param("word") String word);

    List<Product> findByCodeContainsOrderByIdAsc(String word);

    @Query("""
            select p from Product p
            where p.code like :pattern escape '!'
            order by p.id
            """)
    List<Product> escapedLike(@Param("pattern") String pattern);
}
