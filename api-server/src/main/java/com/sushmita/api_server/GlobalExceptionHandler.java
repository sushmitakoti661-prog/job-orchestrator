package com.sushmita.api_server;

import java.time.Instant;
import java.util.List;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

// Converts expected request and job errors into consistent JSON responses.
@RestControllerAdvice
public class GlobalExceptionHandler {

	// Handles missing jobs as HTTP 404 Not Found.
	@ExceptionHandler(JobNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleJobNotFound(
			JobNotFoundException exception,
			HttpServletRequest request) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(error(HttpStatus.NOT_FOUND, exception.getMessage(), request));
	}

	// Handles invalid job state changes as HTTP 409 Conflict.
	@ExceptionHandler(JobStateTransitionException.class)
	public ResponseEntity<ApiErrorResponse> handleJobStateTransition(
			JobStateTransitionException exception,
			HttpServletRequest request) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(error(HttpStatus.CONFLICT, exception.getMessage(), request));
	}

	// Handles worker ownership conflicts as HTTP 409 Conflict.
	@ExceptionHandler(WorkerOwnershipException.class)
	public ResponseEntity<ApiErrorResponse> handleWorkerOwnership(
			WorkerOwnershipException exception,
			HttpServletRequest request) {
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(error(HttpStatus.CONFLICT, exception.getMessage(), request));
	}

	// Handles field validation failures as HTTP 400 Bad Request with field errors.
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ValidationErrorResponse> handleValidationFailure(
			MethodArgumentNotValidException exception,
			HttpServletRequest request) {
		List<FieldValidationError> fieldErrors = exception.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(fieldError -> new FieldValidationError(
						fieldError.getField(),
						fieldError.getDefaultMessage()))
				.toList();
		ApiErrorResponse error = error(HttpStatus.BAD_REQUEST, "Validation failed", request);
		return ResponseEntity.badRequest().body(new ValidationErrorResponse(
				error.timestamp(),
				error.status(),
				error.error(),
				error.message(),
				error.path(),
				fieldErrors));
	}

	// Handles malformed JSON and unreadable enum or value input as HTTP 400.
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableMessage(
			HttpMessageNotReadableException exception,
			HttpServletRequest request) {
		return ResponseEntity.badRequest().body(error(
				HttpStatus.BAD_REQUEST,
				"Request body is malformed or contains an invalid value",
				request));
	}

	// Handles invalid path or query parameter values as HTTP 400.
	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<ApiErrorResponse> handleTypeMismatch(
			MethodArgumentTypeMismatchException exception,
			HttpServletRequest request) {
		return ResponseEntity.badRequest().body(error(
				HttpStatus.BAD_REQUEST,
				"Invalid value for parameter '" + exception.getName() + "'",
				request));
	}

	private ApiErrorResponse error(HttpStatus status, String message, HttpServletRequest request) {
		return new ApiErrorResponse(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getRequestURI());
	}

	// Defines the standard JSON error body.
	public record ApiErrorResponse(
			Instant timestamp,
			int status,
			String error,
			String message,
			String path) {
	}

	// Adds field-specific details to the standard validation error body.
	public record ValidationErrorResponse(
			Instant timestamp,
			int status,
			String error,
			String message,
			String path,
			List<FieldValidationError> fieldErrors) {
	}

	// Identifies a request field and its validation message.
	public record FieldValidationError(String field, String message) {
	}
}
