package com.insurancecompany.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.insurancecompany.dto.ApiResponse;
import com.insurancecompany.dto.PatientDTO;

@FeignClient(name = "PATIENTSERVICE")
public interface PatientClient {

	@GetMapping("/api/patient/getPatientById/{patientId}")
	ApiResponse<PatientDTO> getPatientById(@PathVariable long patientId);

}
