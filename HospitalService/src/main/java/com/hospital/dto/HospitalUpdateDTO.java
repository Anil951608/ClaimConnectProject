package com.hospital.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HospitalUpdateDTO {

	@NotBlank(message = "Hospital name is required")
	private String hospitalName;

	@NotBlank(message = "Hospital Password is required")
	@Size(min = 8, message = "Password must be at least 8 characters long")
	private String hospitalPwd;
}
