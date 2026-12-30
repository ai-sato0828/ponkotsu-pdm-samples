package example;

import org.junit.jupiter.api.Test;

import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

import static example.InquiryPanel.*;
import static org.junit.jupiter.api.Assertions.*;

class InquiryPanelTest {
    @Test
    void getAndJoinWrapTheSameCauseDifferently() {
        SearchUnavailable reason = new SearchUnavailable();
        CompletableFuture<Integer> failed = CompletableFuture.failedFuture(reason);
        ExecutionException getError = assertThrows(ExecutionException.class,
                () -> viaGet(failed));
        CompletionException joinError = assertThrows(CompletionException.class,
                () -> viaJoin(failed));
        assertSame(reason, getError.getCause());
        assertSame(reason, joinError.getCause());
    }

    @Test
    void fallbackHidesTheFailureOnlyInTheNewStage() {
        CompletableFuture<Integer> failed = CompletableFuture.failedFuture(new SearchUnavailable());
        CompletableFuture<Integer> converted = zeroOnFailure(failed);
        assertTrue(failed.isCompletedExceptionally());
        assertFalse(converted.isCompletedExceptionally());
        assertEquals(0, converted.join());
        assertEquals("0件", label(converted));
        assertEquals("取得できません", label(failed));
    }

    @Test
    void successfulZeroIsDifferentFromUnavailable() throws Exception {
        CompletableFuture<Integer> empty = CompletableFuture.completedFuture(0);
        assertEquals(0, viaGet(empty));
        assertEquals(0, viaJoin(empty));
        assertEquals("0件", label(empty));
        assertEquals("3件", label(CompletableFuture.completedFuture(3)));
        assertEquals("取得できません", label(CompletableFuture.failedFuture(new SearchUnavailable())));
    }

    @Test
    void anUnexpectedBugMustNotLookLikeAnEmptyList() {
        IllegalStateException bug = new IllegalStateException("unexpected state");
        CompletableFuture<Integer> source = CompletableFuture.failedFuture(bug);
        CompletionException thrown = assertThrows(CompletionException.class,
                () -> label(source));
        assertSame(bug, thrown.getCause());
    }

    @Test
    void directCancellationIsNotAZeroResult() {
        CompletableFuture<Integer> source = new CompletableFuture<>();
        assertTrue(source.cancel(false));
        assertThrows(CancellationException.class, () -> viaGet(source));
        assertThrows(CancellationException.class, () -> viaJoin(source));
        assertThrows(CancellationException.class, () -> label(source));
        assertEquals(0, zeroOnFailure(source).join());
    }

    @Test
    void failureInALaterStageStillHasTheSearchCause() {
        CompletableFuture<Integer> source = CompletableFuture.completedFuture("east")
                .thenApply(store -> { throw new SearchUnavailable(); });
        assertEquals("取得できません", label(source));
        assertInstanceOf(SearchUnavailable.class,
                assertThrows(ExecutionException.class, () -> viaGet(source)).getCause());
    }
}
