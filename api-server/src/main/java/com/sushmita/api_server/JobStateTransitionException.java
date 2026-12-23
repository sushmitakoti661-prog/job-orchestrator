package com.sushmita.api_server;

// Signals that a job cannot move from its current state to the requested state.
public class JobStateTransitionException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public JobStateTransitionException(JobStatus current, JobStatus next) {
		super("Cannot transition job from " + current + " to " + next);
	}
}
