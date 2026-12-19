package com.hospital.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.hospital.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Handle all uncaught exceptions
	@ExceptionHandler(Exception.class)
	public ApiResponse<String> handleAllException(Exception ex) {
		log.error("Handle All Exception -> Exception: ", ex);
		return new ApiResponse<String>(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage(), null);
	}

	// handle duplicate dataEntry Errors
	@ExceptionHandler(DataIntegrityViolationException.class)
	public ApiResponse<String> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
		log.error("Data Integrity Violation: ", ex);
		return new ApiResponse<>(HttpStatus.CONFLICT, "Hospital with this Email already exist", null);
	}

	// handle invalid credentials like email password
	@ExceptionHandler(InvalidCredentialsException.class)
	public ApiResponse<String> handleInvalidCredentialsException(InvalidCredentialsException ex) {
		log.error("Invaldi Credetials: ", ex);
		return new ApiResponse<String>(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);
	}

	// Handle hospital Not Found Exception
	@ExceptionHandler(ResourceNotFoundException.class)
	public ApiResponse<String> handleResourceNotFoundException(ResourceNotFoundException ex) {
		log.info("ResourceNotFound Exception: ", ex);
		return new ApiResponse<String>(HttpStatus.NOT_FOUND, ex.getMessage(), null);
	}

	// Handle user Not Found Exception
	@ExceptionHandler(UnauthorizedAccessException.class)
	public ApiResponse<String> handleUnauthorizedAccessException(UnauthorizedAccessException ex) {
		log.info("UnauthorizedAccessException: ", ex);
		return new ApiResponse<String>(HttpStatus.UNAUTHORIZED, ex.getMessage(), "Invalid Authorization");
	}

	// Handle Validation Errors
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ApiResponse<String> handleValidationException(MethodArgumentNotValidException ex) {
		log.error("ValidationException: ", ex);
		StringBuilder errors = new StringBuilder();
		ex.getBindingResult().getFieldErrors().forEach(
				error -> errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; "));
		return new ApiResponse<>(HttpStatus.BAD_REQUEST, "Validation error(s): ", errors.toString());
	}

	// Handle Invalid Credentials
	@ExceptionHandler(BadCredentialsException.class)
	public ApiResponse<String> handleBadCredentialsException(BadCredentialsException ex) {
		log.error("Invalid Credentials: ", ex);
		return new ApiResponse<>(HttpStatus.BAD_REQUEST, ex.getMessage(), "Invalid Username or Password");
	}

}
