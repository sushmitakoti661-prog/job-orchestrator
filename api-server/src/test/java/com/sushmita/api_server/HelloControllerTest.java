package com.sushmita.api_server;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class HelloControllerTest {

	private final MockMvc mockMvc = MockMvcBuilders
			.standaloneSetup(new HelloController("api-server"))
			.build();

	@Test
	void returnsApplicationNameAndServerTime() throws Exception {
		mockMvc.perform(get("/api/hello"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.appName").value("api-server"))
				.andExpect(jsonPath("$.serverTime").isString());
	}
}
