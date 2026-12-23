package com.sushmita.api_server;

import java.util.Optional;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Exposes worker claim and job execution endpoints.
@RestController
@RequestMapping("/api/worker")
public class WorkerController {

	private final JobService jobService;

	public WorkerController(JobService jobService) {
		this.jobService = jobService;
	}

	// Claims the next pending job, returning HTTP 204 when none are available.
	@PostMapping("/claim")
	public ResponseEntity<JobResponse> claim(
			// Validates and reads the requesting worker identity.
			@Valid @RequestBody ClaimJobRequest request) {
		Optional<JobResponse> job = jobService.claimJob(request.workerId());
		if (job.isEmpty()) {
			return ResponseEntity.noContent().build();
		}
		return ResponseEntity.ok(job.get());
	}

	// Marks an assigned running job complete and returns HTTP 200.
	@PostMapping("/jobs/{id}/complete")
	public ResponseEntity<JobResponse> complete(
			@PathVariable UUID id,
			// Validates and reads the completing worker identity.
			@Valid @RequestBody CompleteJobRequest request) {
		return ResponseEntity.ok(jobService.completeJob(id, request.workerId()));
	}

	// Marks an assigned running job failed and returns HTTP 200.
	@PostMapping("/jobs/{id}/fail")
	public ResponseEntity<JobResponse> fail(
			@PathVariable UUID id,
			// Validates the worker identity and failure description.
			@Valid @RequestBody FailJobRequest request) {
		return ResponseEntity.ok(jobService.failJob(id, request.workerId(), request.error()));
	}
}
