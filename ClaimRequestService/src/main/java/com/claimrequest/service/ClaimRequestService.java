package com.claimrequest.service;

import java.util.List;

import com.claimrequest.entity.ClaimRequest;

public interface ClaimRequestService {

	ClaimRequest addClaim(ClaimRequest claimRequest);

	List<ClaimRequest> getClaimsByHospitalId(long hospitalId);

	List<ClaimRequest> getClaimsByPatientId(long patientId);

	ClaimRequest findById(long id);

	List<ClaimRequest> getClaimsByInsuranceCompId(long insuranceCompId);

}
