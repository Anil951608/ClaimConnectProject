package com.insurancecompany.service;

import java.util.List;

import com.insurancecompany.dto.ApiResponse;
import com.insurancecompany.dto.HospitalDTO;
import com.insurancecompany.dto.InsuranceCompanyDTO;
import com.insurancecompany.dto.InsuranceCompanyPasswordDTO;
import com.insurancecompany.dto.InsuranceCompanyRegisterDTO;
import com.insurancecompany.dto.InsuranceCompanyUpdateDTO;
import com.insurancecompany.dto.PatientDTO;
import com.insurancecompany.entity.ClaimRequest;

public interface InsuranceCompanyService {

	public InsuranceCompanyDTO registerInsuranceCompany(InsuranceCompanyRegisterDTO insuranceCompanyRegisterDTO);

	public InsuranceCompanyDTO getInsuranceCompanyById(Long id);

	public InsuranceCompanyDTO updateInsuranceCompany(long id, InsuranceCompanyUpdateDTO insuranceComapny);

	public void deleteInsuranceCompany(Long id);

	public InsuranceCompanyDTO loginInsuranceCompany(String email, String password);

	public InsuranceCompanyDTO updatePassword(long id, InsuranceCompanyPasswordDTO insuranceCompany);

	public List<ClaimRequest> getClaimsByInsuranceCompId(long insuranceCompId);

	public ClaimRequest approveClaim(long claimId);

	public ClaimRequest revertClaim(long claimId, String statusMessage);

	public ClaimRequest rejectClaim(long claimId, String statusMessage);

	public List<InsuranceCompanyDTO> getAllICs();

	public ApiResponse<HospitalDTO> getHospitalById(long hospitalId);

	public ApiResponse<PatientDTO> getPatientById(long patientId);

}
