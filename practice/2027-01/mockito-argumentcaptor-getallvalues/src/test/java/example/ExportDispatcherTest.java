package example;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static example.ExportDispatcher.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExportDispatcherTest {
    private final Queue queue = mock(Queue.class);
    private final ExportDispatcher dispatcher = new ExportDispatcher(queue);
    private final ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);

    @Test
    void lastValueAloneDoesNotRevealTheFirstJob() {
        dispatcher.reuse(List.of("SALES", "OPS"));
        verify(queue, times(2)).submit(captor.capture());
        assertEquals("OPS", captor.getValue().department());

        List<Job> jobs = captor.getAllValues();
        assertEquals(2, jobs.size());
        assertSame(jobs.get(0), jobs.get(1));
        assertEquals(List.of("OPS", "OPS"), departments(jobs));
    }

    @Test
    void newJobPerSubmissionPreservesTheTwoDepartments() {
        dispatcher.dispatch(List.of("SALES", "OPS"));
        verify(queue, times(2)).submit(captor.capture());

        List<Job> jobs = captor.getAllValues();
        assertNotSame(jobs.get(0), jobs.get(1));
        assertEquals(List.of("SALES", "OPS"), departments(jobs));
        assertSame(jobs.get(1), captor.getValue());
    }

    @Test
    void readTheDepartmentAtTheInstantOfSubmission() {
        List<String> atCall = new ArrayList<>();
        doAnswer(call -> {
            Job job = call.getArgument(0);
            atCall.add(job.department());
            return null;
        }).when(queue).submit(any(Job.class));

        dispatcher.reuse(List.of("SALES", "OPS"));
        verify(queue, times(2)).submit(captor.capture());
        assertEquals(List.of("SALES", "OPS"), atCall);
        assertEquals(List.of("OPS", "OPS"), departments(captor.getAllValues()));
    }

    @Test
    void evenAfterVerificationAnElementCanStillChange() {
        dispatcher.dispatch(List.of("SALES", "OPS"));
        verify(queue, times(2)).submit(captor.capture());
        List<Job> jobs = captor.getAllValues();
        List<String> copyOfNames = departments(jobs);
        jobs.get(0).changeDepartment("HR");
        assertEquals(List.of("HR", "OPS"), departments(captor.getAllValues()));
        assertEquals(List.of("SALES", "OPS"), copyOfNames);
    }

    @Test
    void sameDepartmentCanAppearInTwoDistinctJobs() {
        dispatcher.dispatch(List.of("OPS", "OPS"));
        verify(queue, times(2)).submit(captor.capture());
        List<Job> jobs = captor.getAllValues();
        assertNotSame(jobs.get(0), jobs.get(1));
        assertEquals(List.of("OPS", "OPS"), departments(jobs));
    }

    @Test
    void emptyBatchDoesNotSubmitAnything() {
        dispatcher.dispatch(List.of());
        verifyNoInteractions(queue);
        assertTrue(captor.getAllValues().isEmpty());
    }

    private List<String> departments(List<Job> jobs) {
        return jobs.stream().map(Job::department).toList();
    }
}
