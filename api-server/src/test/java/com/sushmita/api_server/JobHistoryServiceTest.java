package com.sushmita.api_server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class JobHistoryServiceTest {

	@Test
	void creatingJobRecordsInitialPendingHistory() {
		JobRepository jobRepository = mock(JobRepository.class);
		JobHistoryRepository historyRepository = mock(JobHistoryRepository.class);
		UUID jobId = UUID.randomUUID();
		when(jobRepository.saveAndFlush(any(Job.class))).thenAnswer(invocation -> {
			Job job = invocation.getArgument(0);
			job.setId(jobId);
			return job;
		});
		JobService service = new JobService(jobRepository, historyRepository);

		service.createJob(new CreateJobRequest("name", "type", null, null, null, null, null));

		ArgumentCaptor<JobHistory> historyCaptor = ArgumentCaptor.forClass(JobHistory.class);
		verify(historyRepository).save(historyCaptor.capture());
		JobHistory history = historyCaptor.getValue();
		assertEquals(jobId, history.getJobId());
		assertNull(history.getFromStatus());
		assertEquals(JobStatus.PENDING, history.getToStatus());
	}
}
