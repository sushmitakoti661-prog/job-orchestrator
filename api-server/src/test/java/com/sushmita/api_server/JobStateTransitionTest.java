package com.sushmita.api_server;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class JobStateTransitionTest {

	@Test
	void allowsOnlyConfiguredStateTransitions() {
		assertTrue(JobStatus.PENDING.canTransitionTo(JobStatus.RUNNING));
		assertTrue(JobStatus.PENDING.canTransitionTo(JobStatus.CANCELLED));
		assertTrue(JobStatus.RUNNING.canTransitionTo(JobStatus.COMPLETED));
		assertTrue(JobStatus.RUNNING.canTransitionTo(JobStatus.FAILED));
		assertTrue(JobStatus.RUNNING.canTransitionTo(JobStatus.PENDING));
		assertTrue(JobStatus.FAILED.canTransitionTo(JobStatus.PENDING));
		assertFalse(JobStatus.PENDING.canTransitionTo(JobStatus.PENDING));
		assertFalse(JobStatus.PENDING.canTransitionTo(JobStatus.COMPLETED));
		assertFalse(JobStatus.PENDING.canTransitionTo(JobStatus.FAILED));
		assertFalse(JobStatus.RUNNING.canTransitionTo(JobStatus.RUNNING));
		assertFalse(JobStatus.RUNNING.canTransitionTo(JobStatus.CANCELLED));
		assertFalse(JobStatus.FAILED.canTransitionTo(JobStatus.FAILED));
		assertFalse(JobStatus.FAILED.canTransitionTo(JobStatus.COMPLETED));
		assertFalse(JobStatus.FAILED.canTransitionTo(JobStatus.CANCELLED));
		for (JobStatus next : JobStatus.values()) {
			assertFalse(JobStatus.COMPLETED.canTransitionTo(next));
			assertFalse(JobStatus.CANCELLED.canTransitionTo(next));
		}
	}

	@Test
	void cancellationPersistsTheUpdatedStatus() {
		JobRepository repository = mock(JobRepository.class);
		JobHistoryRepository historyRepository = mock(JobHistoryRepository.class);
		Job job = new Job("name", "type");
		job.setStatus(JobStatus.PENDING);
		UUID id = UUID.randomUUID();
		when(repository.findById(id)).thenReturn(Optional.of(job));
		when(repository.save(job)).thenReturn(job);

		JobResponse response = new JobService(repository, historyRepository).cancelJob(id);

		assertEquals(JobStatus.CANCELLED, response.status());
		assertNotNull(response.updatedAt());
		verify(repository).save(job);
		verify(historyRepository).save(org.mockito.ArgumentMatchers.argThat(history ->
				history.getFromStatus() == JobStatus.PENDING
						&& history.getToStatus() == JobStatus.CANCELLED));
	}

	@Test
	void cancellationRejectsTerminalStateWithoutSaving() {
		JobRepository repository = mock(JobRepository.class);
		JobHistoryRepository historyRepository = mock(JobHistoryRepository.class);
		Job job = new Job("name", "type");
		job.setStatus(JobStatus.COMPLETED);
		UUID id = UUID.randomUUID();
		when(repository.findById(id)).thenReturn(Optional.of(job));

		assertThrows(JobStateTransitionException.class,
				() -> new JobService(repository, historyRepository).cancelJob(id));
		verify(repository, never()).save(job);
		verify(historyRepository, never()).save(org.mockito.ArgumentMatchers.any(JobHistory.class));
	}

	@Test
	void invalidCancellationReturnsConflictErrorBody() throws Exception {
		JobService jobService = mock(JobService.class);
		UUID id = UUID.randomUUID();
		when(jobService.cancelJob(id))
				.thenThrow(new JobStateTransitionException(JobStatus.COMPLETED, JobStatus.CANCELLED));
		MockMvc mockMvc = MockMvcBuilders
				.standaloneSetup(new JobController(jobService))
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();

		mockMvc.perform(post("/api/jobs/{id}/cancel", id))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.timestamp").isString())
				.andExpect(jsonPath("$.status").value(409))
				.andExpect(jsonPath("$.error").value("Conflict"))
				.andExpect(jsonPath("$.message").value("Cannot transition job from COMPLETED to CANCELLED"))
				.andExpect(jsonPath("$.path").value("/api/jobs/" + id + "/cancel"));
	}
}
