package com.insurancecompany.service;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.insurancecompany.entity.ClaimRequest;

@FeignClient(name = "CLAIMREQUESTSERVICE")
public interface ClaimRequestClient {

	@GetMapping("/api/claims/getClaimsByInsuranceCompId/{insuranceCompId}")
	List<ClaimRequest> getClaimsByInsuranceCompId(@PathVariable long insuranceCompId);

	@GetMapping("/api/claims/findById/{id}")
	ClaimRequest findById(@PathVariable long id);

	@PostMapping("api/claims/save")
	ClaimRequest save(@RequestBody ClaimRequest existingClaim);

}
