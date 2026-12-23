package com.sushmita.api_server;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

// Maps one status-change audit entry to the job_history table.
@Entity
@Table(name = "job_history")
public class JobHistory {

	// Maps the unique history-entry identifier.
	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	// Maps the identifier of the related job.
	@Column(name = "job_id", nullable = false, updatable = false)
	private UUID jobId;

	// Stores the previous status name; null for initial job creation.
	@Enumerated(EnumType.STRING)
	@Column(name = "from_status", columnDefinition = "text")
	private JobStatus fromStatus;

	// Stores the resulting status name.
	@Enumerated(EnumType.STRING)
	@Column(name = "to_status", nullable = false, columnDefinition = "text")
	private JobStatus toStatus;

	// Maps an optional explanation for the status change.
	@Column(name = "reason", columnDefinition = "text")
	private String reason;

	// Maps when this audit entry was created.
	@Column(name = "created_at", nullable = false, updatable = false, columnDefinition = "timestamptz")
	private Instant createdAt;

	public JobHistory() {
	}

	public JobHistory(UUID jobId, JobStatus fromStatus, JobStatus toStatus, String reason) {
		this.jobId = jobId;
		this.fromStatus = fromStatus;
		this.toStatus = toStatus;
		this.reason = reason;
	}

	// Generates the entry ID and timestamp before insertion.
	@PrePersist
	protected void onCreate() {
		if (id == null) {
			id = UUID.randomUUID();
		}
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public UUID getJobId() {
		return jobId;
	}

	public void setJobId(UUID jobId) {
		this.jobId = jobId;
	}

	public JobStatus getFromStatus() {
		return fromStatus;
	}

	public void setFromStatus(JobStatus fromStatus) {
		this.fromStatus = fromStatus;
	}

	public JobStatus getToStatus() {
		return toStatus;
	}

	public void setToStatus(JobStatus toStatus) {
		this.toStatus = toStatus;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}
}
