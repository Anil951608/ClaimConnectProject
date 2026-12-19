package com.patient.exception;

public class ClaimNotFoundException extends RuntimeException {

	public ClaimNotFoundException() {
		super("Claim with givem Claim Id not Found");
	}
}
