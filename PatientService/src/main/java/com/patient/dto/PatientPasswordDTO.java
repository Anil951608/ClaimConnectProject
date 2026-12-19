package com.patient.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientPasswordDTO {

	@NotBlank(message = "Patient Old Password is Required")
	private String oldPatientPassword;

	@NotBlank(message = "Patient New Password is Required")
	private String newPatientPassword;
}
