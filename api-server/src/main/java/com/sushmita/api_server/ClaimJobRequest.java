package com.sushmita.api_server;

import jakarta.validation.constraints.NotBlank;

// Carries the validated worker identity for a claim request.
public record ClaimJobRequest(
		// Requires a non-blank worker identifier.
		@NotBlank String workerId) {
}
