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
	CANCELLED
}
