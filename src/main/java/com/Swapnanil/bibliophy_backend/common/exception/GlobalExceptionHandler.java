package com.Swapnanil.bibliophy_backend.common.exception;

import com.Swapnanil.bibliophy_backend.common.response.ApiErrorResponse;
import com.Swapnanil.bibliophy_backend.common.response.FieldErrorDetail;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log =
			LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorResponse> handleValidationFailure(
			MethodArgumentNotValidException exception, HttpServletRequest request) {
		List<FieldErrorDetail> fieldErrors = exception.getBindingResult().getFieldErrors().stream()
				.sorted(Comparator.comparing(FieldError::getField))
				.map(fieldError -> new FieldErrorDetail(
						fieldError.getField(),
						fieldError.getDefaultMessage() == null ? "Invalid value." : fieldError.getDefaultMessage()))
				.toList();

		return errorResponse(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED", "Request validation failed.", request,
				fieldErrors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorResponse> handleUnreadableRequest(
			HttpMessageNotReadableException exception, HttpServletRequest request) {
		return errorResponse(HttpStatus.BAD_REQUEST, "MALFORMED_REQUEST", "Request body is missing or invalid.",
				request, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiErrorResponse> handleUnexpectedFailure(Exception exception, HttpServletRequest request) {

		log.error("Unexpected error occurred while processing request: {}",
				request.getRequestURI(), exception);

		return errorResponse(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_SERVER_ERROR",
				"An unexpected error occurred.", request, List.of());
	}

	private ResponseEntity<ApiErrorResponse> errorResponse(
			HttpStatus status, String errorCode, String message, HttpServletRequest request,
			List<FieldErrorDetail> fieldErrors) {
		ApiErrorResponse response = new ApiErrorResponse(
				Instant.now(), status.value(), errorCode, message, request.getRequestURI(), fieldErrors);
		return ResponseEntity.status(status).body(response);
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiErrorResponse> handleAuthenticationFailure(
			AuthenticationException exception,
			HttpServletRequest request
	) {
		return errorResponse(
				HttpStatus.UNAUTHORIZED,
				"AUTHENTICATION_FAILED",
				"Authentication failed or the provided token is invalid.",
				request,
				List.of()
		);
	}

	@ExceptionHandler(ResourceConflictException.class)
	public ResponseEntity<ApiErrorResponse> handleResourceConflict(ResourceConflictException exception, HttpServletRequest request) {

		return errorResponse(
				HttpStatus.CONFLICT,
				"RESOURCE_CONFLICT",
				exception.getMessage(),
				request,
				List.of()
		);
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ApiErrorResponse> handleResourceNotFound(ResourceNotFoundException exception, HttpServletRequest request) {

		return errorResponse(
				HttpStatus.NOT_FOUND,
				"RESOURCE_NOT_FOUND",
				exception.getMessage(),
				request,
				List.of()
		);
	}
}