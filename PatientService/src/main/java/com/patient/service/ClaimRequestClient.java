package com.patient.service;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.patient.entity.ClaimRequest;

@FeignClient(name = "CLAIMREQUESTSERVICE")
public interface ClaimRequestClient {

	@GetMapping("api/claims/getClaimsByPatientId/{patientId}")
	List<ClaimRequest> getClaimsByPatientId(@PathVariable long patientId);

	@GetMapping("api/claims/findById/{id}")
	ClaimRequest findById(@PathVariable long id);

	@PostMapping("/api/claims/save")
	ClaimRequest save(@RequestBody ClaimRequest existingClaim);

}
