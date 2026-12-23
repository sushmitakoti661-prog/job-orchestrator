package com.sushmita.api_server;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.hibernate.type.format.jackson.Jackson3JsonFormatMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tools.jackson.databind.JsonNode;

class JobPayloadJsonTest {

	@Test
	void postJobBindsAndReturnsJsonObjectPayload() throws Exception {
		JobService jobService = mock(JobService.class);
		when(jobService.createJob(any(CreateJobRequest.class))).thenAnswer(invocation -> {
			CreateJobRequest request = invocation.getArgument(0);
			return new JobResponse(
					UUID.randomUUID(),
					request.name(),
					request.type(),
					request.payload(),
					JobStatus.PENDING,
					null,
					null,
					request.priority() == null ? 5 : request.priority(),
					request.scheduledAt(),
					request.deadlineAt(),
					0,
					request.maxAttempts() == null ? 3 : request.maxAttempts(),
					null,
					null,
					null);
		});
		MockMvc mockMvc = MockMvcBuilders
				.standaloneSetup(new JobController(jobService))
				.build();

		mockMvc.perform(post("/api/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{"name":"example","type":"email","payload":{"recipient":"user@example.com"}}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.payload.recipient").value("user@example.com"));
	}

	@Test
	void hibernateJackson3MapperRoundTripsJsonNode() throws Exception {
		Jackson3JsonFormatMapper mapper = new Jackson3JsonFormatMapper();
		String json = "{\"recipient\":\"user@example.com\"}";

		JsonNode payload = mapper.fromString(json, JsonNode.class);

		org.junit.jupiter.api.Assertions.assertEquals(json, mapper.toString(payload, JsonNode.class));
	}
}
