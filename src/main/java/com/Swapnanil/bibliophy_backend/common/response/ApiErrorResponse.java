package com.Swapnanil.bibliophy_backend.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record ApiErrorResponse(
		Instant timestamp,
		int status,
		String errorCode,
		String message,
		String path,
		List<FieldErrorDetail> fieldErrors) {

	public ApiErrorResponse {
		fieldErrors = fieldErrors == null ? List.of() : List.copyOf(fieldErrors);
	}
}