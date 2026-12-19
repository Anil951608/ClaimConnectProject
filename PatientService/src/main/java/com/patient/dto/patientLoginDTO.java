package com.patient.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class patientLoginDTO {

	@NotBlank(message = "Patient Email is Required")
	@Email(message = "Invalid Email Format")
	private String patientEmail;

	@NotBlank(message = "Patient Password is Required")
	private String patientPassword;
}
