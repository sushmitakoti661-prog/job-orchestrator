package com.sushmita.api_server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class WorkerClaimTest {

	@Test
	void claimsNextPendingJobAndRecordsClaimReason() {
		JobRepository jobRepository = mock(JobRepository.class);
		JobHistoryRepository historyRepository = mock(JobHistoryRepository.class);
		Job job = new Job("name", "type");
		UUID jobId = UUID.randomUUID();
		job.setId(jobId);
		job.setStatus(JobStatus.PENDING);
		job.setAttempts(2);
		when(jobRepository.findFirstByStatusOrderByPriorityAscCreatedAtAsc(JobStatus.PENDING))
				.thenReturn(Optional.of(job));
		when(jobRepository.save(job)).thenReturn(job);

		JobResponse response = new JobService(jobRepository, historyRepository)
				.claimJob("worker-1")
				.orElseThrow();

		assertEquals(jobId, response.id());
		assertEquals(JobStatus.RUNNING, response.status());
		assertEquals("worker-1", response.workerId());
		assertNotNull(response.startedAt());
		assertEquals(3, response.attempts());
		ArgumentCaptor<JobHistory> historyCaptor = ArgumentCaptor.forClass(JobHistory.class);
		verify(historyRepository).save(historyCaptor.capture());
		JobHistory history = historyCaptor.getValue();
		assertEquals(JobStatus.PENDING, history.getFromStatus());
		assertEquals(JobStatus.RUNNING, history.getToStatus());
		assertEquals("claimed by worker-1", history.getReason());
		verify(jobRepository).findFirstByStatusOrderByPriorityAscCreatedAtAsc(JobStatus.PENDING);
	}

	@Test
	void returnsEmptyWhenNoPendingJobCanBeClaimed() {
		JobRepository jobRepository = mock(JobRepository.class);
		JobHistoryRepository historyRepository = mock(JobHistoryRepository.class);
		when(jobRepository.findFirstByStatusOrderByPriorityAscCreatedAtAsc(JobStatus.PENDING))
				.thenReturn(Optional.empty());

		Optional<JobResponse> response = new JobService(jobRepository, historyRepository)
				.claimJob("worker-1");

		assertTrue(response.isEmpty());
		verify(jobRepository, never()).save(any(Job.class));
		verify(historyRepository, never()).save(any(JobHistory.class));
	}
}
