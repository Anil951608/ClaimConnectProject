package com.hospital.service;

import java.util.List;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.HospitalDTO;
import com.hospital.dto.HospitalLoginDTO;
import com.hospital.dto.HospitalPasswordDTO;
import com.hospital.dto.HospitalRequestDTO;
import com.hospital.dto.InsuranceCompanyDTO;
import com.hospital.dto.PatientDTO;
import com.hospital.entity.ClaimRequest;

public interface HospitalService {

	public HospitalDTO registerHospital(HospitalRequestDTO hospitalRequestDTO);

	public String authenticationAndGetToken(HospitalLoginDTO hospitalLoginDTO);

	public HospitalDTO getHospitalById(Long id);

	public HospitalDTO updatePassword(long id, HospitalPasswordDTO hospitalPasswordDTO);

	public void deleteHospital(Long id);

	public HospitalDTO loginHospital(HospitalLoginDTO hospitalLoginDTO);

	public ClaimRequest generateClaimRequest(ClaimRequest claimRequest, long hospitalId);

	public ClaimRequest updateClaimRequest(ClaimRequest claimRequest);

	public List<ClaimRequest> getClaimsByHospitalId(long hospitalId);

	public ApiResponse<PatientDTO> getPatientByEmail(String email);

	public ApiResponse<PatientDTO> getPatientById(long patientId);

	public ApiResponse<InsuranceCompanyDTO> getIcById(long insuranceCompId);

}
