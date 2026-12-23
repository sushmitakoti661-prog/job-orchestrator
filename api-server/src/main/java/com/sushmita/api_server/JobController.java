package com.sushmita.api_server;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// Exposes job operations as JSON REST endpoints.
@RestController
// Adds /api/jobs as the base path for every endpoint in this controller.
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	// Handles job creation and returns HTTP 201 Created with the new job.
	@PostMapping
	public ResponseEntity<JobResponse> createJob(
			// Runs the request's Jakarta validation constraints.
			@Valid
			// Deserializes the JSON body into the creation request.
			@RequestBody CreateJobRequest request) {
		JobResponse response = jobService.createJob(request);
		URI location = URI.create("/api/jobs/" + response.id());
		return ResponseEntity.created(location).body(response);
	}

	// Handles lookup by UUID and returns HTTP 200 OK with the job.
	@GetMapping("/{id}")
	public ResponseEntity<JobResponse> getJob(
			// Converts the path segment to a UUID.
			@PathVariable UUID id) {
		return ResponseEntity.ok(jobService.getJob(id));
	}

	// Cancels a job and returns HTTP 200 OK with its updated state.
	@PostMapping("/{id}/cancel")
	public ResponseEntity<JobResponse> cancelJob(
			// Converts the path segment to the job UUID.
			@PathVariable UUID id) {
		return ResponseEntity.ok(jobService.cancelJob(id));
	}

	// Returns the job's status history in ascending creation-time order.
	@GetMapping("/{id}/history")
	public ResponseEntity<List<JobHistoryResponse>> getJobHistory(
			// Converts the path segment to the job UUID.
			@PathVariable UUID id) {
		return ResponseEntity.ok(jobService.getJobHistory(id));
	}

	// Lists matching jobs as a paged result and returns HTTP 200 OK.
	@GetMapping
	public ResponseEntity<Page<JobResponse>> listJobs(
			// Optionally filters results by job status.
			@RequestParam(required = false) JobStatus status,
			// Optionally filters results by job type.
			@RequestParam(required = false) String type,
			// Binds page, size, and sort query parameters.
			Pageable pageable) {
		return ResponseEntity.ok(jobService.listJobs(status, type, pageable));
	}
}
