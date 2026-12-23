package com.sushmita.api_server;

import java.time.Instant;
import java.util.UUID;

import tools.jackson.databind.JsonNode;

// Represents a job and its persisted state in API responses.
public record JobResponse(
		// Maps the job identifier.
		UUID id,
		// Maps the job name.
		String name,
		// Maps the job type.
		String type,
		// Maps the structured JSON payload.
		JsonNode payload,
		// Maps the current job status.
		JobStatus status,
		// Maps the worker currently assigned to the job.
		String workerId,
		// Maps when the current execution started.
		Instant startedAt,
		// Maps the scheduling priority.
		int priority,
		// Maps the scheduled start time.
		Instant scheduledAt,
		// Maps the completion deadline.
		Instant deadlineAt,
		// Maps the number of execution attempts.
		int attempts,
		// Maps the maximum number of execution attempts.
		int maxAttempts,
		// Maps the most recent execution error, if any.
		String lastError,
		// Maps the job creation time.
		Instant createdAt,
		// Maps the most recent update time.
		Instant updatedAt) {

	// Copies all response fields from the persisted job entity.
	public static JobResponse from(Job job) {
		return new JobResponse(
				job.getId(),
				job.getName(),
				job.getType(),
				job.getPayload(),
				job.getStatus(),
				job.getWorkerId(),
				job.getStartedAt(),
				job.getPriority(),
				job.getScheduledAt(),
				job.getDeadlineAt(),
				job.getAttempts(),
				job.getMaxAttempts(),
				job.getLastError(),
				job.getCreatedAt(),
				job.getUpdatedAt());
	}
}
