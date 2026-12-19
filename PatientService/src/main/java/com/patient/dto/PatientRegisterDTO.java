package com.patient.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PatientRegisterDTO {

	@NotBlank(message = "Patient Name is Required")
	private String patientName;

	@NotBlank(message = "Patient Email is Required")
	@Email(message = "Invalid Email Format")
	@Column(unique = true)
	private String patientEmail;

	@NotBlank(message = "Patient Password is Required")
	private String patientPassword;

	@NotNull(message = "Insurance Company ID is Required")
	private Long insuranceCompanyId;
}
