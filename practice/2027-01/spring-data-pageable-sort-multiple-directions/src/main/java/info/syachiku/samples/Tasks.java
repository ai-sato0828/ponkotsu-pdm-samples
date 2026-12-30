package info.syachiku.samples;

import org.springframework.data.jpa.repository.JpaRepository;

public interface Tasks extends JpaRepository<WorkItem, Long> {}
