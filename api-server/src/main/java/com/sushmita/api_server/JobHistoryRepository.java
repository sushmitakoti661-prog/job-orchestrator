package com.sushmita.api_server;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

// Provides CRUD operations and ordered history lookup for job entries.
public interface JobHistoryRepository extends JpaRepository<JobHistory, UUID> {

	// Spring Data derives the job filter and ascending creation-time order.
	List<JobHistory> findByJobIdOrderByCreatedAtAsc(UUID jobId);
}
