package com.Swapnanil.bibliophy_backend.common.exception;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.Swapnanil.bibliophy_backend.common.response.ApiResponse;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTest {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();
	}

	@Test
	void returnsSuccessResponseEnvelope() throws Exception {
		mockMvc.perform(get("/test/success"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.message").value("Loaded successfully"))
				.andExpect(jsonPath("$.data").value("book"));
	}

	@Test
	void mapsUnreadableRequestBodyToSafeClientError() throws Exception {
		mockMvc.perform(post("/test/echo")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.errorCode").value("MALFORMED_REQUEST"))
				.andExpect(jsonPath("$.message").value("Request body is missing or invalid."))
				.andExpect(jsonPath("$.path").value("/test/echo"))
				.andExpect(jsonPath("$.fieldErrors").doesNotExist());
	}

	@Test
	void mapsUnexpectedFailureToGenericServerErrorWithoutLeakingDetails() throws Exception {
		mockMvc.perform(get("/test/failure"))
				.andExpect(status().isInternalServerError())
				.andExpect(jsonPath("$.errorCode").value("INTERNAL_SERVER_ERROR"))
				.andExpect(jsonPath("$.message").value("An unexpected error occurred."))
				.andExpect(content().string(not(containsString("database-secret"))));
	}

	@RestController
	static class TestController {

		@GetMapping("/test/success")
		ApiResponse<String> success() {
			return ApiResponse.success("Loaded successfully", "book");
		}

		@PostMapping("/test/echo")
		ApiResponse<String> echo(@RequestBody Map<String, String> request) {
			return ApiResponse.success("Received request", request.get("value"));
		}

		@GetMapping("/test/failure")
		ApiResponse<Void> failure() {
			throw new IllegalStateException("database-secret");
		}
	}
}