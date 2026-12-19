package com.hospital.dto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalRequestDTO {

	@NotBlank(message = "Hospital Name Required")
	private String hospitalName;

	@Column(unique = true)
	@NotBlank(message = "Hospital Email Required")
	@Email(message = "Invalid Email Format")
	private String hospitalEmail;

	@NotBlank(message = "Hospital Password Required")
	@Size(min = 8, message = "Password must be at least 8 characters long")
	private String hospitalPwd;

}
