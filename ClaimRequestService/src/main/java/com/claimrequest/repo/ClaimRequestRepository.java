package com.claimrequest.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.claimrequest.entity.ClaimRequest;

public interface ClaimRequestRepository extends JpaRepository<ClaimRequest, Long> {

	List<ClaimRequest> findByHospitalId(long hospitalId);

	List<ClaimRequest> findByPatientId(long PatientId);

	List<ClaimRequest> findByInsuranceCompanyId(long insuranceCompId);

}
