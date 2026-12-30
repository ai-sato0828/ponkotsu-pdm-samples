package example;

import java.util.List;

public final class ExportDispatcher {
    public interface Queue {
        void submit(Job job);
    }

    public static final class Job {
        private String department;

        public Job(String department) {
            this.department = department;
        }

        public String department() {
            return department;
        }

        public void changeDepartment(String department) {
            this.department = department;
        }
    }

    private final Queue queue;

    public ExportDispatcher(Queue queue) {
        this.queue = queue;
    }

    // 比較用。渡した後も同じ依頼を書き換える。
    public void reuse(List<String> departments) {
        Job job = new Job("");
        for (String department : departments) {
            job.changeDepartment(department);
            queue.submit(job);
        }
    }

    public void dispatch(List<String> departments) {
        for (String department : departments) {
            queue.submit(new Job(department));
        }
    }
}
