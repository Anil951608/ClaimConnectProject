package com.patient.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException() {
		super("Patient Not Found with Given Id");
	}

	public ResourceNotFoundException(String msg) {
		super(msg);
	}

}
