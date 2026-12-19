package com.hospital.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Hospital {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long hospitalId;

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
