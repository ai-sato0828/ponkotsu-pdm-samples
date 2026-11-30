package example.pdm;

import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DataJpaTest
class RegistrationConstraintTest {
    @Autowired
    RegistrationRepository repository;

    @BeforeEach
    void insertExistingRegistration() {
        repository.saveAndFlush(new Registration("REQ-101"));
    }

    @Test
    void saveCanReturnBeforeUniqueConstraintIsChecked() {
        Registration pending = assertDoesNotThrow(() -> repository.save(new Registration("REQ-101")));
        assertThat(pending.id()).isNotNull();

        DataIntegrityViolationException error =
                assertThrows(DataIntegrityViolationException.class, repository::flush);
        assertThat(error.getMostSpecificCause()).isInstanceOfSatisfying(
                SQLException.class, sql -> assertThat(sql.getSQLState()).isEqualTo("23505"));
    }

    @Test
    void duplicateIsRejectedWhenFlushed() {
        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(new Registration("REQ-101")));
    }

    @Test
    void differentCodeCanBeFlushed() {
        Registration inserted = repository.saveAndFlush(new Registration("REQ-102"));
        assertThat(inserted.id()).isNotNull();
    }
}
