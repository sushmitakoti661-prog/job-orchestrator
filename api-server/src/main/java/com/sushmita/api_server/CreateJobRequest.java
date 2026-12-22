package com.sushmita.api_server;

import java.time.Instant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import tools.jackson.databind.JsonNode;

// Carries validated client input for creating a job.
public record CreateJobRequest(
		// Requires a name containing at least one non-whitespace character.
		@NotBlank String name,
		// Requires a type containing at least one non-whitespace character.
		@NotBlank String type,
		// Accepts optional structured JSON input.
		JsonNode payload,
		// Limits an optional priority to the inclusive range 1 through 10.
		@Min(1) @Max(10) Integer priority,
		// Accepts an optional scheduled start time.
		Instant scheduledAt,
		// Accepts an optional completion deadline.
		Instant deadlineAt,
		// Requires an optional attempt limit to be at least one.
		@Min(1) Integer maxAttempts) {
}
