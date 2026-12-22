package com.sushmita.api_server;

import java.util.UUID;

// Signals that the requested job does not exist.
public class JobNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public JobNotFoundException(UUID id) {
		super("Job not found: " + id);
	}
}
