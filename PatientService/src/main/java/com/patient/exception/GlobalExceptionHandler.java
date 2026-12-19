package com.patient.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.patient.dto.ApiResponse;
import com.patient.dto.PatientDTO;

@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// Handle all uncaught exceptions
	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleAllExceptions(Exception ex) {
		log.error("Exception: ", ex);
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
//	@ResponseStatus(HttpStatus.CONFLICT)
	public ApiResponse<String> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
		log.error("Data integrity violation: ", ex);
		return new ApiResponse<>(HttpStatus.CONFLICT, "Patient with this email already exists", null);
	}

	// Handle Patient Not Found Exception
	@ExceptionHandler(ResourceNotFoundException.class)
	public ApiResponse<PatientDTO> handleResourceNotFoundException(ResourceNotFoundException ex) {
		log.error("ResourceNotFoundException: ", ex);
		return new ApiResponse<>(HttpStatus.NOT_FOUND, ex.getMessage(), null);

	}

	// Handle insurance company Not Found Exception
	@ExceptionHandler(InvalidCredentialsException.class)
	public ApiResponse<PatientDTO> handleInvalidCredentialsException(InvalidCredentialsException ex) {
		log.error("ResourceNotFoundException: ", ex);

		return new ApiResponse<>(HttpStatus.UNAUTHORIZED, ex.getMessage(), null);

	}

	// Handle Validation Errors
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<String> handleValidationException(MethodArgumentNotValidException ex) {
		log.error("ValidationException: ", ex);
		StringBuilder errors = new StringBuilder();
		ex.getBindingResult().getFieldErrors().forEach(
				error -> errors.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; "));
		return new ResponseEntity<>("Validation error(s): " + errors.toString(), HttpStatus.BAD_REQUEST);
	}

	// Handle Invalid Credentials
	@ExceptionHandler(BadCredentialsException.class)
	public ApiResponse<String> handleBadCredentialsException(BadCredentialsException ex) {
		log.error("Invalid Credentials: ", ex);
		return new ApiResponse<>(HttpStatus.BAD_REQUEST, ex.getMessage(), "Invalid Username or Password");
	}
}
