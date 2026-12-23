package com.sushmita.api_server;

public enum JobStatus {
	/** The job is waiting to be run. */
	PENDING,
	/** The job is currently executing. */
	RUNNING,
	/** The job finished successfully. */
	COMPLETED,
	/** The job finished with an error. */
	FAILED,
	/** The job was cancelled before completion. */
	CANCELLED;

	// Returns whether this state may move to the requested next state.
	public boolean canTransitionTo(JobStatus next) {
		return switch (this) {
			case PENDING -> next == RUNNING || next == CANCELLED;
			case RUNNING -> next == COMPLETED || next == FAILED || next == PENDING;
			case FAILED -> next == PENDING;
			case COMPLETED, CANCELLED -> false;
		};
	}
}
