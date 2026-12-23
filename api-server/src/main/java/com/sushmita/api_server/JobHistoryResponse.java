package com.sushmita.api_server;

import java.time.Instant;
import java.util.UUID;

// Represents a job status-change entry in API responses.
public record JobHistoryResponse(
		UUID id,
		UUID jobId,
		JobStatus fromStatus,
		JobStatus toStatus,
		String reason,
		Instant createdAt) {

	// Copies the public history fields from the persisted entity.
	public static JobHistoryResponse from(JobHistory history) {
		return new JobHistoryResponse(
				history.getId(),
				history.getJobId(),
				history.getFromStatus(),
				history.getToStatus(),
				history.getReason(),
				history.getCreatedAt());
	}
}
