package com.sushmita.api_server;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// JpaRepository provides CRUD operations and paged listing for Job.
public interface JobRepository extends JpaRepository<Job, UUID> {

	// Spring Data derives a status filter from the method name and entity property.
	Page<Job> findByStatus(JobStatus status, Pageable pageable);

	// Spring Data derives a type filter from the method name and entity property.
	Page<Job> findByType(String type, Pageable pageable);

	// Spring Data combines both property filters because the method name uses And.
	Page<Job> findByStatusAndType(JobStatus status, String type, Pageable pageable);

	// Finds the next claimable job by lowest priority number, then oldest creation time.
	Optional<Job> findFirstByStatusOrderByPriorityAscCreatedAtAsc(JobStatus status);
}
