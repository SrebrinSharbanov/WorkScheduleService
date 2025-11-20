package com.workschedule.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

	private GlobalExceptionHandler globalExceptionHandler;

	@BeforeEach
	void setUp() {
		globalExceptionHandler = new GlobalExceptionHandler();
	}

	@Test
	void testHandleIllegalArgumentException() {
		IllegalArgumentException exception = new IllegalArgumentException("Test error message");

		ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleIllegalArgumentException(exception);

		assertNotNull(response);
		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(400, response.getBody().get("status"));
		assertEquals("Bad Request", response.getBody().get("error"));
		assertEquals("Test error message", response.getBody().get("message"));
		assertNotNull(response.getBody().get("timestamp"));
	}

	@Test
	void testHandleFileProcessingException() {
		FileProcessingException exception = new FileProcessingException("File processing error");

		ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleFileProcessingException(exception);

		assertNotNull(response);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(500, response.getBody().get("status"));
		assertEquals("File Processing Error", response.getBody().get("error"));
		assertEquals("File processing error", response.getBody().get("message"));
		assertNotNull(response.getBody().get("timestamp"));
	}

	@Test
	void testHandleGenericException() {
		Exception exception = new RuntimeException("Unexpected error");

		ResponseEntity<Map<String, Object>> response = globalExceptionHandler.handleGenericException(exception);

		assertNotNull(response);
		assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
		assertNotNull(response.getBody());
		assertEquals(500, response.getBody().get("status"));
		assertEquals("Internal Server Error", response.getBody().get("error"));
		assertEquals("An unexpected error occurred. Please try again later.", response.getBody().get("message"));
		assertNotNull(response.getBody().get("timestamp"));
	}
}

