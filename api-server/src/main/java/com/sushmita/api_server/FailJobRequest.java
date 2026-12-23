package com.sushmita.api_server;

import jakarta.validation.constraints.NotBlank;

// Carries the worker identity and error for a failed job request.
public record FailJobRequest(
		// Requires the identifier of the worker reporting the failure.
		@NotBlank String workerId,
		// Requires a non-blank failure description.
		@NotBlank String error) {
}
