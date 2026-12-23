package com.Swapnanil.bibliophy_backend.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.Swapnanil.bibliophy_backend.common.response.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class RequestValidationTest {

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
				.setControllerAdvice(new GlobalExceptionHandler())
				.build();
	}

	@Test
	void mapsInvalidRequestToValidationErrorWithFieldDetails() throws Exception {
		mockMvc.perform(post("/test/validate")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\" \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
				.andExpect(jsonPath("$.message").value("Request validation failed."))
				.andExpect(jsonPath("$.fieldErrors[0].field").value("name"))
				.andExpect(jsonPath("$.fieldErrors[0].message").value("Name must not be blank"));
	}

	@Test
	void acceptsAValidRequest() throws Exception {
		mockMvc.perform(post("/test/validate")
					.contentType(MediaType.APPLICATION_JSON)
					.content("{\"name\":\"Bibliophy\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.success").value(true))
				.andExpect(jsonPath("$.data").value("Bibliophy"));
	}

	@RestController
	static class TestController {

		@PostMapping("/test/validate")
		ApiResponse<String> validate(@Valid @RequestBody TestRequest request) {
			return ApiResponse.success("Request accepted", request.name());
		}
	}

	static record TestRequest(@NotBlank(message = "Name must not be blank") String name) {
	}
}