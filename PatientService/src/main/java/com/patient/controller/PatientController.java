package com.patient.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.patient.dto.ApiResponse;
import com.patient.dto.HospitalDTO;
import com.patient.dto.InsuranceCompanyDTO;
import com.patient.dto.PatientDTO;
import com.patient.dto.PatientPasswordDTO;
import com.patient.dto.PatientRegisterDTO;
import com.patient.dto.patientLoginDTO;
import com.patient.entity.ClaimRequest;
import com.patient.service.PatientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/patient")
public class PatientController {

	private final PatientService patientService;

	public PatientController(PatientService patientService) {
		this.patientService = patientService;
	}

	@PostMapping("/signup")
	public ApiResponse<PatientDTO> registerPatient(@Valid @RequestBody PatientRegisterDTO patient) {
		PatientDTO registerPatientDTO = patientService.registerPatient(patient);
		return new ApiResponse<PatientDTO>(HttpStatus.CREATED, "Patient Registered Successfully", registerPatientDTO);
	}

	@PostMapping("/authenticate")
	public ApiResponse<String> authenticateAndGenerateToken(@Valid @RequestBody patientLoginDTO patientLoginDTO) {
		String token = patientService.authenticateAndGenerateToken(patientLoginDTO);
		return new ApiResponse<String>(HttpStatus.FOUND, "Patient Sign-in Successfully", token);
	}

	@GetMapping("/getPatientById/{patientId}")
	public ApiResponse<PatientDTO> getPatientById(@PathVariable long patientId) {
		PatientDTO patientDTO = patientService.getPatientById(patientId);
		return new ApiResponse<PatientDTO>(HttpStatus.OK, "Patient Retrieved SUccessfully", patientDTO);
	}

	@GetMapping("/getPatientByEmail")
	public ApiResponse<PatientDTO> getPatientByEmail(@RequestParam String email) {
		PatientDTO patientDTo = patientService.getPatientByEmail(email);
		return new ApiResponse<PatientDTO>(HttpStatus.OK, "Patient Retrieved Successfully", patientDTo);
	}

	@PutMapping("/updatePassword")
	public ApiResponse<PatientDTO> updatePassword(@RequestHeader("userId") String userId,
			@RequestBody PatientPasswordDTO patientPasswordDTO) {
		long id = Long.parseLong(userId);
		PatientDTO patientDTO = patientService.updatePassword(id, patientPasswordDTO);
		return new ApiResponse<PatientDTO>(HttpStatus.OK, "Patient Password Updated Successfully", patientDTO);
	}

	@DeleteMapping("/deletePatient/{id}")
	public ApiResponse<String> deletePatient(@PathVariable long id) {
		patientService.deletePatient(id);
		return new ApiResponse<String>(HttpStatus.OK, "Patient Deleted Successfully", "success");
	}

	@PostMapping("/login")
	public ApiResponse<PatientDTO> loginPatient(@RequestParam String email, @RequestParam String password) {
		PatientDTO patient = patientService.loginPatient(email, password);
		return new ApiResponse<PatientDTO>(HttpStatus.OK, "Patient Logged-in Successfully", patient);
	}

	@GetMapping("/getClaims")
	public ApiResponse<List<ClaimRequest>> getClaimsByPatientId(@RequestHeader String patientID) {
		long patientId = Long.parseLong(patientID);
		List<ClaimRequest> claims = patientService.getClaimsByPatientId(patientId);
		return new ApiResponse<List<ClaimRequest>>(HttpStatus.OK, "Successfully Retrieving claims", claims);
	}

	@PutMapping("acceptClaim/{id}")
	public ApiResponse<ClaimRequest> acceptClaim(@PathVariable long id) {
		ClaimRequest claim = patientService.acceptClaim(id);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim Accepted Successfully", claim);
	}

	@PutMapping("revertClaim/{id}")
	public ApiResponse<ClaimRequest> revertClaim(@PathVariable long id, @RequestBody String statusMessage) {
		ClaimRequest claim = patientService.revertClaim(id, statusMessage);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim Reverted Successfully", claim);
	}

	@PutMapping("rejectClaim/{id}")
	public ApiResponse<ClaimRequest> rejectClaim(@PathVariable long id, @RequestBody String statusMessage) {
		ClaimRequest claim = patientService.rejectClaim(id, statusMessage);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim Rejected Successfully", claim);
	}

	@GetMapping("/getHospitalById/{hospitalId}")
	public ApiResponse<HospitalDTO> getHospitalById(@PathVariable long hospitalId) {
		return patientService.getHospitalById(hospitalId);
	}

	@GetMapping("/getIcById/{insuranceCompId}")
	public ApiResponse<InsuranceCompanyDTO> getIcById(@PathVariable long insuranceCompId) {
		return patientService.getIcById(insuranceCompId);
	}

}
