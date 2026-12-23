package com.sushmita.api_server;

import java.time.Instant;
import java.util.UUID;

import tools.jackson.databind.JsonNode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

// Maps this entity to the jobs table.
@Entity
@Table(name = "jobs")
public class Job {

	// Maps the UUID primary key.
	@Id
	@Column(name = "id", nullable = false, updatable = false)
	private UUID id;

	// Maps the required job name.
	@Column(name = "name", nullable = false, columnDefinition = "text")
	private String name;

	// Maps the required job type.
	@Column(name = "type", nullable = false, columnDefinition = "text")
	private String type;

	// Maps JSON data using Hibernate's native JSON support.
	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "payload", columnDefinition = "jsonb")
	private JsonNode payload;

	// Stores enum names as text, matching the database column.
	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false, columnDefinition = "text")
	private JobStatus status = JobStatus.PENDING;

	// Maps the worker currently assigned to the job.
	@Column(name = "worker_id", columnDefinition = "text")
	private String workerId;

	// Maps when the current execution started.
	@Column(name = "started_at", columnDefinition = "timestamptz")
	private Instant startedAt;

	// Maps the required scheduling priority.
	@Column(name = "priority", nullable = false)
	private int priority = 5;

	// Maps the optional time when the job becomes eligible to run.
	@Column(name = "scheduled_at", columnDefinition = "timestamptz")
	private Instant scheduledAt;

	// Maps the optional deadline for the job.
	@Column(name = "deadline_at", columnDefinition = "timestamptz")
	private Instant deadlineAt;

	// Maps the number of execution attempts so far.
	@Column(name = "attempts", nullable = false)
	private int attempts;

	// Maps the maximum allowed execution attempts.
	@Column(name = "max_attempts", nullable = false)
	private int maxAttempts = 3;

	// Maps details of the most recent execution failure.
	@Column(name = "last_error", columnDefinition = "text")
	private String lastError;

	// Maps when the job was created.
	@Column(name = "created_at", nullable = false, columnDefinition = "timestamptz")
	private Instant createdAt;

	// Maps when the job was last updated.
	@Column(name = "updated_at", nullable = false, columnDefinition = "timestamptz")
	private Instant updatedAt;

	public Job() {
	}

	public Job(String name, String type) {
		this.name = name;
		this.type = type;
	}

	// Initializes generated identifiers and timestamps before the first insert.
	@PrePersist
	protected void onCreate() {
		Instant now = Instant.now();
		if (id == null) {
			id = UUID.randomUUID();
		}
		if (createdAt == null) {
			createdAt = now;
		}
		if (updatedAt == null) {
			updatedAt = now;
		}
	}

	// Refreshes the update timestamp before each database update.
	@PreUpdate
	protected void onUpdate() {
		updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public JsonNode getPayload() {
		return payload;
	}

	public void setPayload(JsonNode payload) {
		this.payload = payload;
	}

	public JobStatus getStatus() {
		return status;
	}

	public void setStatus(JobStatus status) {
		this.status = status;
	}

	public String getWorkerId() {
		return workerId;
	}

	public void setWorkerId(String workerId) {
		this.workerId = workerId;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public int getPriority() {
		return priority;
	}

	public void setPriority(int priority) {
		this.priority = priority;
	}

	public Instant getScheduledAt() {
		return scheduledAt;
	}

	public void setScheduledAt(Instant scheduledAt) {
		this.scheduledAt = scheduledAt;
	}

	public Instant getDeadlineAt() {
		return deadlineAt;
	}

	public void setDeadlineAt(Instant deadlineAt) {
		this.deadlineAt = deadlineAt;
	}

	public int getAttempts() {
		return attempts;
	}

	public void setAttempts(int attempts) {
		this.attempts = attempts;
	}

	public int getMaxAttempts() {
		return maxAttempts;
	}

	public void setMaxAttempts(int maxAttempts) {
		this.maxAttempts = maxAttempts;
	}

	public String getLastError() {
		return lastError;
	}

	public void setLastError(String lastError) {
		this.lastError = lastError;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(Instant createdAt) {
		this.createdAt = createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(Instant updatedAt) {
		this.updatedAt = updatedAt;
	}
}
