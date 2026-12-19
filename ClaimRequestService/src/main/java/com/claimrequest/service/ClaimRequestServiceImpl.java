package com.claimrequest.service;

import com.claimrequest.repo.ClaimRequestRepository;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.claimrequest.entity.ClaimRequest;
import com.claimrequest.exception.ResourceNotFoundException;

@Service
public class ClaimRequestServiceImpl implements ClaimRequestService {

	private static final Logger log = LoggerFactory.getLogger(ClaimRequestServiceImpl.class);

	private final ClaimRequestRepository claimRequestRepository;

	ClaimRequestServiceImpl(ClaimRequestRepository claimRequestRepository) {
		this.claimRequestRepository = claimRequestRepository;
	}

	@Override
	public ClaimRequest addClaim(ClaimRequest claimRequest) {
		log.info("Adding Claims for Patient ID: {} ", claimRequest.getPatientId());
		ClaimRequest existClaimRequest = claimRequestRepository.findById(claimRequest.getId()).orElse(null);
		if (existClaimRequest == null) {
			return claimRequestRepository.save(claimRequest);
		}
		return claimRequestRepository.save(setValue(claimRequest, existClaimRequest));
//		setValue(claimRequest, existClaimRequest);
//		setVlaues(existClaimRequest);

	}

	private ClaimRequest setValue(ClaimRequest claimRequest, ClaimRequest existClaimRequest) {
		existClaimRequest.setHospitalId(claimRequest.getHospitalId());
		existClaimRequest.setInsuranceCompanyId(claimRequest.getInsuranceCompanyId());
		existClaimRequest.setLastUpdatedBy(claimRequest.getLastUpdatedBy());
		existClaimRequest.setPatientId(claimRequest.getPatientId());
		existClaimRequest.setPrice(claimRequest.getPrice());
		existClaimRequest.setStatus(claimRequest.getStatus());
		existClaimRequest.setStatusMessage(claimRequest.getStatusMessage());
		existClaimRequest.setSynopsis(claimRequest.getSynopsis());
		return existClaimRequest;
	}

//	private ClaimRequest setVlaues(ClaimRequest existClaimRequest) {
//		return;
//	}

	@Override
	public List<ClaimRequest> getClaimsByHospitalId(long hospitalId) {
		log.info("Fetching Claims By Hospital ID: {} ", hospitalId);
		return claimRequestRepository.findByHospitalId(hospitalId);
	}

	@Override
	public List<ClaimRequest> getClaimsByPatientId(long patientId) {
		log.info("Fetching Claims by Patient ID: {} ", patientId);
		return claimRequestRepository.findByPatientId(patientId);
	}

	@Override
	public List<ClaimRequest> getClaimsByInsuranceCompId(long insuranceCompId) {
		log.info("Fetching claims by insurance id: {}", insuranceCompId);
		return claimRequestRepository.findByInsuranceCompanyId(insuranceCompId);
	}

	@Override
	public ClaimRequest findById(long id) {
		log.info("Fetching Claims by Id: {} ", id);
		return claimRequestRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("ClaimRequest not found with id: " + id));
	}

}
