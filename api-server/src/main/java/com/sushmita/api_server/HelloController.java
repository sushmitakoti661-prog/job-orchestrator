package com.sushmita.api_server;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Marks this class as a REST controller and serializes returned values as JSON.
@RestController
public class HelloController {

	private final String appName;

	// Injects the configured Spring application name.
	public HelloController(@Value("${spring.application.name}") String appName) {
		this.appName = appName;
	}

	// Maps GET requests at /api/hello to this handler.
	@GetMapping("/api/hello")
	public HelloResponse hello() {
		return new HelloResponse(appName, Instant.now());
	}

	public record HelloResponse(String appName, Instant serverTime) {
	}
}
