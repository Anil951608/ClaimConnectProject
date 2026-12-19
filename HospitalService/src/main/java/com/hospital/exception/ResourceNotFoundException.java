package com.hospital.exception;

public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException() {
		super("Hospital not Found with Given Id");
	}

	public ResourceNotFoundException(String msg) {
		super(msg);
	}

}
