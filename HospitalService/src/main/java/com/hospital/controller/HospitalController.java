package com.hospital.controller;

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

import com.hospital.dto.ApiResponse;
import com.hospital.dto.HospitalDTO;
import com.hospital.dto.HospitalLoginDTO;
import com.hospital.dto.HospitalPasswordDTO;
import com.hospital.dto.HospitalRequestDTO;
import com.hospital.dto.InsuranceCompanyDTO;
import com.hospital.dto.PatientDTO;
import com.hospital.entity.ClaimRequest;
import com.hospital.service.HospitalService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/hospital")
public class HospitalController {

	private final HospitalService hospitalService;

	public HospitalController(HospitalService hospitalService) {
		this.hospitalService = hospitalService;
	}

	/**
	 * Registers a new Hospital.
	 * 
	 * @param hospital The hospital entity to be registered.
	 * @return ApiResponse containing the hospitalDTO and a success message.
	 * 
	 */
	@PostMapping("/signup")
	public ApiResponse<HospitalDTO> registerHospital(@Valid @RequestBody HospitalRequestDTO hospitalRequestDTO) {
		HospitalDTO registeredHospital = hospitalService.registerHospital(hospitalRequestDTO);
		return new ApiResponse<>(HttpStatus.CREATED, "Hospital Registerd Successfully", registeredHospital);

	}

	@PostMapping("/authenticate")
	public ApiResponse<String> authenticationAndGetToken(@Valid @RequestBody HospitalLoginDTO hospitalLoginDTO) {
		String token = hospitalService.authenticationAndGetToken(hospitalLoginDTO);
		return new ApiResponse<>(HttpStatus.FOUND, "Hospital Sign-In Successfully", token);
	}

	/**
	 * Retrieves a hospital by their ID.
	 * 
	 * @param userId The unique identifier of the hospital.
	 * @return ApiResponse containing the HospitalDTO and a success message.
	 */
	@GetMapping("/getHospital")
	public ApiResponse<HospitalDTO> getHospital(@RequestHeader("userId") String userId) {
		Long id = Long.parseLong(userId);
		HospitalDTO hospital = hospitalService.getHospitalById(id);
		return new ApiResponse<HospitalDTO>(HttpStatus.OK, "Hospital Retrieved successfully", hospital);
	}

	@GetMapping("/getHospitalById/{id}")
	public ApiResponse<HospitalDTO> getHospital(@PathVariable long id) {
		HospitalDTO hospital = hospitalService.getHospitalById(id);
		return new ApiResponse<HospitalDTO>(HttpStatus.OK, "Hospital Retrieved successfully", hospital);
	}

	/**
	 * Update the existing Hospital's Password
	 * 
	 * @param userId              hospital's id
	 * @param hospitalPasswordDTO dto with updated password
	 * @return ApiResponse containing the updated HospitalDTO and a success message
	 */

	@PutMapping("/updatePassword")
	public ApiResponse<HospitalDTO> updateHospital(@RequestHeader("userId") String userId,
			@Valid @RequestBody HospitalPasswordDTO hospitalPasswordDTO) {

		long id = Long.parseLong(userId);
		HospitalDTO updatedHospital = hospitalService.updatePassword(id, hospitalPasswordDTO);
		return new ApiResponse<HospitalDTO>(HttpStatus.OK, "Hospital Password Update Successfully", updatedHospital);
	}

	/**
	 * Deletes the hospital by id
	 * 
	 * @param id The unique identifier of the hospital to be deleted.
	 * @return ApiResponse containing a success message
	 */

	@DeleteMapping("/deleteHospital/{id}")
	public ApiResponse<String> deleteHospital(@PathVariable Long id) {
		hospitalService.deleteHospital(id);
		return new ApiResponse<String>(HttpStatus.OK, "Hospital Deleted Successfully", "success");
	}

	/**
	 * Authenticate a Hospital using HospitalLoginDTO DTO
	 * 
	 * @param hospitalLoginDTO dto with email and password
	 * @return ApiResponse containing the HospitalDTO and a success message.
	 */

	@PostMapping("/login")
	public ApiResponse<HospitalDTO> loginHospital(@Valid @RequestBody HospitalLoginDTO hospitalLoginDTO) {
		HospitalDTO hospital = hospitalService.loginHospital(hospitalLoginDTO);
		return new ApiResponse<HospitalDTO>(HttpStatus.OK, "Login Successful", hospital);
	}

	@PostMapping("/addClaim")
	public ApiResponse<ClaimRequest> generateClaimRequest(@RequestBody ClaimRequest claimRequest,
			@RequestHeader("hospitalID") String hospitalID) {
		long hospitalId = Long.parseLong(hospitalID);
		ClaimRequest claim = hospitalService.generateClaimRequest(claimRequest, hospitalId);
		return new ApiResponse<ClaimRequest>(HttpStatus.CREATED, "Claim Generated Successfully", claim);
	}

	@PutMapping("/updateClaim")
	public ApiResponse<ClaimRequest> updateClaimRequest(@RequestBody ClaimRequest claimRequest) {
		ClaimRequest claim = hospitalService.updateClaimRequest(claimRequest);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Update Claim Successfully", claim);
	}

	@GetMapping("/getClaimsByHospitalId")
	public ApiResponse<List<ClaimRequest>> getClaimsByHospitalId(@RequestHeader("userId") String hospitalID) {
		long hospitalId = Long.parseLong(hospitalID);
		List<ClaimRequest> claims = hospitalService.getClaimsByHospitalId(hospitalId);
		return new ApiResponse<List<ClaimRequest>>(HttpStatus.FOUND, "claims Retrieved Successfully", claims);
	}
	
	@GetMapping("/getPatientByEmail")
	public ApiResponse<PatientDTO> getPatientByEmail(@RequestParam String email){
		return hospitalService.getPatientByEmail(email);
	}
	@GetMapping("/getPatientById/{patientId}")
	public ApiResponse<PatientDTO> getPatientById(@PathVariable long patientId){
		return hospitalService.getPatientById(patientId);
	}
	
	@GetMapping("/getIcById/{insuranceCompId}")
	public ApiResponse<InsuranceCompanyDTO> getIcById(@PathVariable long insuranceCompId){
		return hospitalService.getIcById(insuranceCompId);
	}
}
