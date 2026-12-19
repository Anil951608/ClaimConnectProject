package com.patient.service;

import java.util.List;

import com.patient.dto.ApiResponse;
import com.patient.dto.HospitalDTO;
import com.patient.dto.InsuranceCompanyDTO;
import com.patient.dto.PatientDTO;
import com.patient.dto.PatientPasswordDTO;
import com.patient.dto.PatientRegisterDTO;
import com.patient.dto.patientLoginDTO;
import com.patient.entity.ClaimRequest;

public interface PatientService {

	public PatientDTO registerPatient(PatientRegisterDTO patient);

	public String authenticateAndGenerateToken(patientLoginDTO patientLoginDTO);

	public PatientDTO getPatientById(long patientId);

	public PatientDTO getPatientByEmail(String email);

	public PatientDTO updatePassword(long id, PatientPasswordDTO patientPasswordDTO);

	public void deletePatient(long id);

	public PatientDTO loginPatient(String email, String password);

	public List<ClaimRequest> getClaimsByPatientId(long patientId);

	public ClaimRequest acceptClaim(long id);

	public ClaimRequest revertClaim(long id, String statusMessage);

	public ClaimRequest rejectClaim(long id, String statusMessage);

	public ApiResponse<HospitalDTO> getHospitalById(long hospitalId);

	public ApiResponse<InsuranceCompanyDTO> getIcById(long insuranceCompId);

}
