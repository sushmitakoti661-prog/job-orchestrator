package com.sushmita.api_server;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Implements job creation, lookup, and filtered listing operations.
@Service
public class JobService {

	private static final int DEFAULT_PRIORITY = 5;
	private static final int DEFAULT_MAX_ATTEMPTS = 3;

	private final JobRepository jobRepository;
	private final JobHistoryRepository jobHistoryRepository;

	public JobService(JobRepository jobRepository, JobHistoryRepository jobHistoryRepository) {
		this.jobRepository = jobRepository;
		this.jobHistoryRepository = jobHistoryRepository;
	}

	// Applies creation defaults, saves the job, and maps the saved entity.
	@Transactional
	public JobResponse createJob(CreateJobRequest request) {
		Job job = new Job(request.name(), request.type());
		job.setPayload(request.payload());
		job.setStatus(JobStatus.PENDING);
		job.setPriority(request.priority() != null ? request.priority() : DEFAULT_PRIORITY);
		job.setScheduledAt(request.scheduledAt());
		job.setDeadlineAt(request.deadlineAt());
		job.setAttempts(0);
		job.setMaxAttempts(request.maxAttempts() != null
				? request.maxAttempts()
				: DEFAULT_MAX_ATTEMPTS);

		Job savedJob = jobRepository.saveAndFlush(job);
		jobHistoryRepository.save(new JobHistory(
				savedJob.getId(),
				null,
				JobStatus.PENDING,
				null));
		return JobResponse.from(savedJob);
	}

	// Loads one job by UUID or throws a domain-specific not-found exception.
	public JobResponse getJob(UUID id) {
		Job job = jobRepository.findById(id)
				.orElseThrow(() -> new JobNotFoundException(id));
		return JobResponse.from(job);
	}

	// Cancels a job when its current state allows the transition.
	@Transactional
	public JobResponse cancelJob(UUID id) {
		Job job = jobRepository.findById(id)
				.orElseThrow(() -> new JobNotFoundException(id));
		transition(job, JobStatus.CANCELLED, null);
		return JobResponse.from(jobRepository.save(job));
	}

	// Claims the highest-priority oldest pending job for a worker, if one exists.
	@Transactional
	public Optional<JobResponse> claimJob(String workerId) {
		Optional<Job> pendingJob = jobRepository
				.findFirstByStatusOrderByPriorityAscCreatedAtAsc(JobStatus.PENDING);
		if (pendingJob.isEmpty()) {
			return Optional.empty();
		}

		Job job = pendingJob.get();
		job.setWorkerId(workerId);
		job.setStartedAt(Instant.now());
		job.setAttempts(job.getAttempts() + 1);
		transition(job, JobStatus.RUNNING, "claimed by " + workerId);
		return Optional.of(JobResponse.from(jobRepository.save(job)));
	}

	// Completes a running job only when the requesting worker owns it.
	@Transactional
	public JobResponse completeJob(UUID id, String workerId) {
		Job job = findJobOwnedBy(id, workerId);
		transition(job, JobStatus.COMPLETED, null);
		return JobResponse.from(jobRepository.save(job));
	}

	// Fails a running job and stores its error when the requesting worker owns it.
	@Transactional
	public JobResponse failJob(UUID id, String workerId, String error) {
		Job job = findJobOwnedBy(id, workerId);
		job.setLastError(error);
		transition(job, JobStatus.FAILED, null);
		return JobResponse.from(jobRepository.save(job));
	}

	// Returns a job's audit entries from oldest to newest, or reports a missing job.
	@Transactional(readOnly = true)
	public List<JobHistoryResponse> getJobHistory(UUID id) {
		if (!jobRepository.existsById(id)) {
			throw new JobNotFoundException(id);
		}
		return jobHistoryRepository.findByJobIdOrderByCreatedAtAsc(id)
				.stream()
				.map(JobHistoryResponse::from)
				.toList();
	}

	// Uses the repository query matching the supplied filters and maps the page.
	public Page<JobResponse> listJobs(JobStatus status, String type, Pageable pageable) {
		Page<Job> jobs;
		if (status != null && type != null) {
			jobs = jobRepository.findByStatusAndType(status, type, pageable);
		} else if (status != null) {
			jobs = jobRepository.findByStatus(status, pageable);
		} else if (type != null) {
			jobs = jobRepository.findByType(type, pageable);
		} else {
			jobs = jobRepository.findAll(pageable);
		}
		return jobs.map(JobResponse::from);
	}

	// Validates each state change before updating the entity and recording history.
	private void transition(Job job, JobStatus next, String reason) {
		JobStatus current = job.getStatus();
		if (!current.canTransitionTo(next)) {
			throw new JobStateTransitionException(current, next);
		}
		job.setStatus(next);
		job.setUpdatedAt(Instant.now());
		jobHistoryRepository.save(new JobHistory(job.getId(), current, next, reason));
	}

	private Job findJobOwnedBy(UUID id, String workerId) {
		Job job = jobRepository.findById(id)
				.orElseThrow(() -> new JobNotFoundException(id));
		if (!Objects.equals(job.getWorkerId(), workerId)) {
			throw new WorkerOwnershipException(id);
		}
		return job;
	}
}
