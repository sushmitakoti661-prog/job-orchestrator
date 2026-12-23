package com.sushmita.api_server;

import java.util.UUID;

// Signals that the request worker does not own the running job.
public class WorkerOwnershipException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public WorkerOwnershipException(UUID jobId) {
		super("Worker is not assigned to job " + jobId);
	}
}
