package com.sushmita.api_server;

import jakarta.validation.constraints.NotBlank;

// Carries the validated worker identity for a completion request.
public record CompleteJobRequest(
		// Requires the identifier of the worker completing the job.
		@NotBlank String workerId) {
}
