package com.claimrequest.controller;

import com.claimrequest.service.ClaimRequestService;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.claimrequest.entity.ClaimRequest;

@RestController
@RequestMapping("/api/claims")
public class ClaimRequestController {
	private final ClaimRequestService claimRequestService;

	ClaimRequestController(ClaimRequestService claimRequestService) {
		this.claimRequestService = claimRequestService;
	}

	@PostMapping("/save")
	public ClaimRequest addClaim(@RequestBody ClaimRequest claimRequest) {
		return claimRequestService.addClaim(claimRequest);
	}

	@GetMapping("/getClaimsByHospitalId/{hospitalId}")
	public List<ClaimRequest> getClaimsByHospitalId(@PathVariable long hospitalId) {
		return claimRequestService.getClaimsByHospitalId(hospitalId);
	}
	
	@GetMapping("/getClaimsByPatientId/{patientId}")
	public List<ClaimRequest> getClaimsByPatientId(@PathVariable long patientId){
		return claimRequestService.getClaimsByPatientId(patientId);
	}
	
	@GetMapping("/getClaimsByInsuranceCompId/{insuranceCompId}")
	public List<ClaimRequest> getClaimsByInsuranceCompId(@PathVariable long insuranceCompId){
		return claimRequestService.getClaimsByInsuranceCompId(insuranceCompId);
	}
	
	@GetMapping("/findById/{id}")
	public ClaimRequest findById(@PathVariable long id) {
		return claimRequestService.findById(id);
	}
}
