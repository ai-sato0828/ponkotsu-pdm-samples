package example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@JdbcTest
class DeskLookupTest {
    @Autowired JdbcTemplate jdbc;
    private DeskLookup lookup;

    @BeforeEach
    void createDesks() {
        jdbc.execute("""
                create table if not exists desk(
                    id bigint primary key, code varchar(20) not null, note varchar(40)
                )
                """);
        jdbc.update("insert into desk values (1, 'EAST', '2階'), (2, 'NORTH', null), "
                + "(3, 'WEST', '1階'), (4, 'WEST', '1階')");
        lookup = new DeskLookup(jdbc);
    }

    @Test
    void noRowThrowsEvenWhenWrappedInAnOptional() {
        var ex = assertThrowsExactly(EmptyResultDataAccessException.class,
                () -> lookup.requiredNoteColumn("SOUTH"));
        assertEquals(1, ex.getExpectedSize());
        assertEquals(0, ex.getActualSize());
        assertThrowsExactly(EmptyResultDataAccessException.class, () -> lookup.wrapColumn("SOUTH"));
        assertTrue(lookup.findDesk("SOUTH").isEmpty());
    }

    @Test
    void oneNullColumnStillMeansThereIsADesk() {
        assertNull(lookup.requiredNoteColumn("NORTH"));
        assertEquals(Optional.empty(), lookup.wrapColumn("NORTH"));
        DeskLookup.Desk desk = lookup.findDesk("NORTH").orElseThrow();
        assertEquals(2L, desk.id());
        assertNull(desk.note());
    }

    @Test
    void oneNonNullNoteCanBeReadEitherWay() {
        assertEquals("2階", lookup.requiredNoteColumn("EAST"));
        assertEquals(Optional.of("2階"), lookup.wrapColumn("EAST"));
        assertEquals(new DeskLookup.Desk(1, "2階"), lookup.findDesk("EAST").orElseThrow());
    }

    @Test
    void twoRowsWithTheSameNoteMustNotBeSilentlyMerged() {
        var ex = assertThrowsExactly(IncorrectResultSizeDataAccessException.class,
                () -> lookup.requiredNoteColumn("WEST"));
        assertEquals(1, ex.getExpectedSize());
        assertEquals(2, ex.getActualSize());
        var duplicate = assertThrowsExactly(IncorrectResultSizeDataAccessException.class,
                () -> lookup.findDesk("WEST"));
        assertEquals(2, duplicate.getActualSize());
    }

    @Test
    void countReturnsOneRowContainingZero() {
        String count = "select count(*) from desk where code = ?";
        assertEquals(0L, jdbc.queryForObject(count, Long.class, "SOUTH"));
        assertEquals(2L, jdbc.queryForObject(count, Long.class, "WEST"));
    }
}
