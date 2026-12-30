package example;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LabelPoolTest {
    @Test
    void whenCallsTakeDuringStubbing() {
        LabelPool pool = spy(new LabelPool());
        var error = assertThrows(IllegalStateException.class,
                () -> when(pool.take("EAST")).thenReturn("TEST"));
        assertEquals("ラベル切れ: EAST", error.getMessage());
        assertEquals(1, pool.realCalls());
    }

    @Test
    void evenASuccessfulWhenConsumesARealLabel() {
        LabelPool pool = spy(new LabelPool());
        pool.add("EAST", "E-01");
        assertEquals(1, pool.remaining("EAST"));

        when(pool.take("EAST")).thenReturn("TEST");

        assertEquals(1, pool.realCalls());
        assertEquals(0, pool.remaining("EAST"));
        assertEquals("TEST", pool.take("EAST"));
        assertEquals(1, pool.realCalls());
    }

    @Test
    void doReturnKeepsTheLabelUntilARealCall() {
        LabelPool pool = spy(new LabelPool());
        pool.add("EAST", "E-01");
        doReturn("TEST").when(pool).take("EAST");
        assertEquals(0, pool.realCalls());
        assertEquals("TEST", pool.take("EAST"));
        assertEquals(0, pool.realCalls());
        assertEquals(1, pool.remaining("EAST"));
        verify(pool).take("EAST");
    }

    @Test
    void doReturnDoesNotCoverAnotherArea() {
        LabelPool pool = spy(new LabelPool());
        doReturn("TEST").when(pool).take("EAST");
        assertEquals("TEST", pool.take("EAST"));
        assertEquals(0, pool.realCalls());

        var error = assertThrows(IllegalStateException.class, () -> pool.take("WEST"));
        assertEquals("ラベル切れ: WEST", error.getMessage());
        assertEquals(1, pool.realCalls());
    }

    @Test
    void plainMockHasNoRealStockToConsume() {
        LabelPool pool = mock(LabelPool.class);
        when(pool.take("EAST")).thenReturn("TEST");
        assertEquals("TEST", pool.take("EAST"));
        assertNull(pool.take("WEST"));
    }
}
