package com.insurancecompany.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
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

import com.insurancecompany.dto.ApiResponse;
import com.insurancecompany.dto.HospitalDTO;
import com.insurancecompany.dto.InsuranceCompanyDTO;
import com.insurancecompany.dto.InsuranceCompanyLoginDTO;
import com.insurancecompany.dto.InsuranceCompanyPasswordDTO;
import com.insurancecompany.dto.InsuranceCompanyRegisterDTO;
import com.insurancecompany.dto.InsuranceCompanyUpdateDTO;
import com.insurancecompany.dto.PatientDTO;
import com.insurancecompany.entity.ClaimRequest;
import com.insurancecompany.entity.InsuranceCompany;
import com.insurancecompany.repo.InsuranceCompanyRepository;
import com.insurancecompany.service.InsuranceCompanyService;
import com.insurancecompany.utils.JwtUtils;

@RestController
@RequestMapping("/api/insuranceComp")
public class InsuranceCompanyController {

	private final InsuranceCompanyService insuranceCompanyService;

	private final AuthenticationManager authenticationManager;

	private final InsuranceCompanyRepository insuranceCompanyRepository;

	private final JwtUtils jwtUtils;

	public InsuranceCompanyController(InsuranceCompanyService insuranceCompanyService,
			AuthenticationManager authenticationManager, InsuranceCompanyRepository insuranceCompanyRepository,
			JwtUtils jwtUtils) {
		this.insuranceCompanyService = insuranceCompanyService;
		this.authenticationManager = authenticationManager;
		this.insuranceCompanyRepository = insuranceCompanyRepository;
		this.jwtUtils = jwtUtils;
	}

	/**
	 * Registers a new insurance company.
	 *
	 * @param insuranceCompany The insurance company entity to be registered.
	 * @return ApiResponse containing the registered InsuranceCompanyDTO and a
	 *         success message.
	 */
	@PostMapping("/signup")
	public ApiResponse<InsuranceCompanyDTO> registerPatient(
			@RequestBody InsuranceCompanyRegisterDTO insuranceCompanyRegisterDTO) {
		InsuranceCompanyDTO registeredCompany = insuranceCompanyService
				.registerInsuranceCompany(insuranceCompanyRegisterDTO);
		return new ApiResponse<>(HttpStatus.CREATED, "Insurance company registered successfully", registeredCompany);
	}

	@PostMapping("/authenticate")
	public ApiResponse<String> authenticateAndGetToken(@RequestBody InsuranceCompanyLoginDTO insuranceCompanyLoginDTO) {

		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				insuranceCompanyLoginDTO.getInsuranceCompEmail(), insuranceCompanyLoginDTO.getInsuranceCompPwd()));

		if (authentication.isAuthenticated()) {

			InsuranceCompany foundUser = insuranceCompanyRepository
					.findByInsuranceCompEmail(insuranceCompanyLoginDTO.getInsuranceCompEmail()).orElse(null);

			String token = jwtUtils.generateToken(foundUser.getInsuranceCompEmail(), foundUser.getInsuranceCompId(),
					"Insurance");

			return new ApiResponse<>(HttpStatus.FOUND, "Insurance Company signed-in successfully", token);

		} else {
			throw new UsernameNotFoundException("Invalid User Request!!");
		}
	}

	/**
	 * Retrieves an insurance company by their ID.
	 *
	 * @param id The unique identifier of the insurance company.
	 * @return ApiResponse containing the InsuranceCompanyDTO and a success message.
	 */
	@GetMapping("/getIc")
	public ApiResponse<InsuranceCompanyDTO> getInsuranceCompany(@RequestHeader String userId) {
		long id = Long.parseLong(userId);
		InsuranceCompanyDTO company = insuranceCompanyService.getInsuranceCompanyById(id);
		return new ApiResponse<>(HttpStatus.OK, "Insurance company retrieved successfully", company);
	}

	@GetMapping("/getIcById/{id}")
	public ApiResponse<InsuranceCompanyDTO> getIcById(@PathVariable("id") long id) {
		InsuranceCompanyDTO company = insuranceCompanyService.getInsuranceCompanyById(id);
		return new ApiResponse<>(HttpStatus.OK, "Insurance company retrieved successfully", company);
	}

	/**
	 * Updates an existing insurance company's information.
	 *
	 * @param insuranceCompany The insurance company entity with updated
	 *                         information.
	 * @return ApiResponse containing the updated InsuranceCompanyDTO and a success
	 *         message.
	 */
	@PutMapping("/update")
	public ApiResponse<InsuranceCompanyDTO> updateInsuranceCompany(@RequestHeader("userId") String userId,
			@RequestBody InsuranceCompanyUpdateDTO insuranceCompany) {
		long id = Long.parseLong(userId);
		InsuranceCompanyDTO updatedCompany = insuranceCompanyService.updateInsuranceCompany(id, insuranceCompany);
		return new ApiResponse<>(HttpStatus.OK, "Insurance company updated successfully", updatedCompany);
	}

	@PutMapping("/updatePassword")
	public ApiResponse<InsuranceCompanyDTO> updatePassword(@RequestHeader("userId") String userId,
			@RequestBody InsuranceCompanyPasswordDTO insuranceCompany) {
		long id = Long.parseLong(userId);
		InsuranceCompanyDTO updatedCompany = insuranceCompanyService.updatePassword(id, insuranceCompany);
		return new ApiResponse<>(HttpStatus.OK, "Insurance company password updated successfully", updatedCompany);
	}

	/**
	 * Deletes an insurance company by their ID.
	 *
	 * @param id The unique identifier of the insurance company to be deleted.
	 * @return ApiResponse containing a success message.
	 */
	@DeleteMapping("/{id}")
	public ApiResponse<String> deleteInsuranceCompany(@PathVariable Long id) {
		insuranceCompanyService.deleteInsuranceCompany(id);
		return new ApiResponse<>(HttpStatus.OK, "Insurance company deleted successfully", "Success");
	}

	/**
	 * Authenticates an insurance company using email and password.
	 *
	 * @param email    The insurance company's email address.
	 * @param password The insurance company's password.
	 * @return ApiResponse containing the InsuranceCompanyDTO and a success message.
	 */
	@PostMapping("/login")
	public ApiResponse<InsuranceCompanyDTO> loginInsuranceCompany(@RequestParam String email,
			@RequestParam String password) {
		InsuranceCompanyDTO company = insuranceCompanyService.loginInsuranceCompany(email, password);
		return new ApiResponse<>(HttpStatus.OK, "Login Success", company);
	}

	@GetMapping("/getClaimsByInsuranceCompId")
	public ApiResponse<List<ClaimRequest>> getClaimsByInsuranceCompId(@RequestHeader String insuranceCompID) {
		long insuranceCompId = Long.parseLong(insuranceCompID);
		List<ClaimRequest> claims = insuranceCompanyService.getClaimsByInsuranceCompId(insuranceCompId);
		return new ApiResponse<List<ClaimRequest>>(HttpStatus.OK, "Claims retrieved successfully", claims);

	}

	@PutMapping("/approveClaim/{claimId}")
	public ApiResponse<ClaimRequest> approveClaim(@PathVariable long claimId) {
		ClaimRequest claim = insuranceCompanyService.approveClaim(claimId);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim approved successfully", claim);
	}

	@PutMapping("/revertClaim/{claimId}")
	public ApiResponse<ClaimRequest> revertClaim(@PathVariable long claimId, @RequestBody String statusMessage) {
		ClaimRequest claim = insuranceCompanyService.revertClaim(claimId, statusMessage);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim reverted successfully", claim);
	}

	@PutMapping("/rejectClaim/{claimId}")
	public ApiResponse<ClaimRequest> rejectClaim(@PathVariable long claimId, @RequestBody String statusMessage) {
		ClaimRequest claim = insuranceCompanyService.rejectClaim(claimId, statusMessage);
		return new ApiResponse<ClaimRequest>(HttpStatus.OK, "Claim rejected successfully", claim);
	}

	@GetMapping("/getAllICs")
	public ApiResponse<List<InsuranceCompanyDTO>> getAllICs() {
		List<InsuranceCompanyDTO> allInsuranceCompany = insuranceCompanyService.getAllICs();
		return new ApiResponse<List<InsuranceCompanyDTO>>(HttpStatus.OK, "Insurance companies retrieved successfully",
				allInsuranceCompany);
	}

	@GetMapping("/getHospitalById/{hospitalId}")
	public ApiResponse<HospitalDTO> getHospitalById(@PathVariable long hospitalId) {
		return insuranceCompanyService.getHospitalById(hospitalId);
	}

	@GetMapping("/getPatientById/{patientId}")
	public ApiResponse<PatientDTO> getPatientById(@PathVariable long patientId) {
		return insuranceCompanyService.getPatientById(patientId);
	}

}
