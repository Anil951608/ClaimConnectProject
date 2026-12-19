package com.insurancecompany.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.insurancecompany.dto.ApiResponse;
import com.insurancecompany.dto.HospitalDTO;
import com.insurancecompany.dto.InsuranceCompanyDTO;
import com.insurancecompany.dto.InsuranceCompanyPasswordDTO;
import com.insurancecompany.dto.InsuranceCompanyRegisterDTO;
import com.insurancecompany.dto.InsuranceCompanyUpdateDTO;
import com.insurancecompany.dto.PatientDTO;
import com.insurancecompany.entity.ClaimRequest;
import com.insurancecompany.entity.InsuranceCompany;
import com.insurancecompany.exception.ClaimNotFoundException;
import com.insurancecompany.exception.InvalidCredentialsException;
import com.insurancecompany.exception.ResourceNotFoundException;
import com.insurancecompany.repo.InsuranceCompanyRepository;

@Service
public class InsuranceCompanyServiceImpl implements InsuranceCompanyService {

	// Logger instance for logging information and errors
	private static final Logger log = LoggerFactory.getLogger(InsuranceCompanyServiceImpl.class);

	// Repository for performing CRUD operations on InsuranceCompany entities
	private final InsuranceCompanyRepository icRepo;

	private final PasswordEncoder passwordEncoder;

	private final ClaimRequestClient claimRequestClient;

	private final PatientClient patientClient;

	private final HospitalClient hospitalClient;

	public InsuranceCompanyServiceImpl(InsuranceCompanyRepository icRepo, PasswordEncoder passwordEncoder,
			ClaimRequestClient claimRequestClient, PatientClient patientClient, HospitalClient hospitalClient) {
		this.icRepo = icRepo;
		this.passwordEncoder = passwordEncoder;
		this.claimRequestClient = claimRequestClient;
		this.patientClient = patientClient;
		this.hospitalClient = hospitalClient;
	}

	/**
	 * Registers a new insurance company in the system.
	 *
	 * @param insuranceCompany The insurance company entity to be registered.
	 * @return InsuranceCompanyDTO Data transfer object of the saved insurance
	 *         company.
	 */
	@Override
	public InsuranceCompanyDTO registerInsuranceCompany(InsuranceCompanyRegisterDTO insuranceCompanyRegisterDTO) {
		log.info("Registering insurance company: {}", insuranceCompanyRegisterDTO.getInsuranceCompName());
		InsuranceCompany insuranceCompany = convertToEntity(insuranceCompanyRegisterDTO);
		insuranceCompany.setInsuranceCompPwd(passwordEncoder.encode(insuranceCompanyRegisterDTO.getInsuranceCompPwd()));
		InsuranceCompany savedCompany = icRepo.save(insuranceCompany);
		return convertToDTO(savedCompany);
	}

	/**
	 * Retrieves an insurance company by their unique ID.
	 *
	 * @param id The unique identifier of the insurance company.
	 * @return InsuranceCompanyDTO Data transfer object of the retrieved insurance
	 *         company.
	 * @throws ResourceNotFoundException If the insurance company is not found.
	 */
	@Override
	public InsuranceCompanyDTO getInsuranceCompanyById(Long id) {
		log.info("Fetching insurance company with id: {}", id);
		InsuranceCompany company = icRepo.findById(id).orElseThrow(ResourceNotFoundException::new);
		return convertToDTO(company);
	}

	/**
	 * Updates an existing insurance company's details.
	 *
	 * @param insuranceCompany The insurance company entity with updated
	 *                         information.
	 * @return InsuranceCompanyDTO Data transfer object of the updated insurance
	 *         company.
	 * @throws ResourceNotFoundException If the insurance company does not exist.
	 */
	@Override
	public InsuranceCompanyDTO updateInsuranceCompany(long id, InsuranceCompanyUpdateDTO insuranceCompany) {
		log.info("Updating insurance company with id: {}", id);
		InsuranceCompany existingRecord = icRepo.findById(id).orElse(null);
		if (existingRecord == null) {
			throw new ResourceNotFoundException();
		}
		if (passwordEncoder.matches(insuranceCompany.getInsuranceCompPwd(), existingRecord.getInsuranceCompPwd())) {
			existingRecord.setInsuranceCompName(insuranceCompany.getInsuranceCompName());
			InsuranceCompany savedCompany = icRepo.save(existingRecord);
			return convertToDTO(savedCompany);
		} else {
			throw new InvalidCredentialsException();
		}
	}

	/**
	 * Deletes an insurance company from the system by their ID.
	 *
	 * @param id The unique identifier of the insurance company to be deleted.
	 * @throws ResourceNotFoundException If the insurance company does not exist.
	 */
	@Override
	public void deleteInsuranceCompany(Long id) {
		log.info("Deleting insurance company with id: {}", id);
		if (!icRepo.existsById(id)) {
			throw new ResourceNotFoundException();
		}
		icRepo.deleteById(id);
	}

	/**
	 * Authenticates an insurance company based on email and password.
	 *
	 * @param email    The insurance company's email address.
	 * @param password The insurance company's password.
	 * @return InsuranceCompanyDTO Data transfer object of the authenticated
	 *         insurance company.
	 * @throws ResourceNotFoundException If authentication fails.
	 */
	@Override
	public InsuranceCompanyDTO loginInsuranceCompany(String email, String password) {
		InsuranceCompany existingRecord = icRepo.findInsuranceCompanyByEmail(email);
		if (existingRecord != null && passwordEncoder.matches(password, existingRecord.getInsuranceCompPwd())) {
			log.info("Login successful for insurance company with email: {}", email);
			return convertToDTO(existingRecord);
		}
		throw new ResourceNotFoundException("Invalid email or password");
	}

	@Override
	public InsuranceCompanyDTO updatePassword(long id, InsuranceCompanyPasswordDTO insuranceCompany) {

		log.info("Updating insurance company with id: {}", id);
		InsuranceCompany existingRecord = icRepo.findById(id).orElse(null);
		if (existingRecord == null) {
			throw new ResourceNotFoundException();
		}
		if (passwordEncoder.matches(insuranceCompany.getOldInsuranceCompPwd(), existingRecord.getInsuranceCompPwd())) {
			existingRecord.setInsuranceCompPwd(passwordEncoder.encode(insuranceCompany.getNewInsuranceCompPwd()));
			InsuranceCompany savedCompany = icRepo.save(existingRecord);
			return convertToDTO(savedCompany);
		} else {
			throw new InvalidCredentialsException();
		}
	}

	@Override
	public List<ClaimRequest> getClaimsByInsuranceCompId(long insuranceCompId) {
		log.info("Fetching all Claims by Insurance Comoany ID: {} ", insuranceCompId);
		InsuranceCompany existingInsuranceComp = icRepo.findById(insuranceCompId).orElse(null);
		if (existingInsuranceComp != null) {
			return claimRequestClient.getClaimsByInsuranceCompId(insuranceCompId);
		}
		throw new ResourceNotFoundException();
	}

	@Override
	public ClaimRequest approveClaim(long claimId) {
		log.info("Approving claim by Claim ID: {} ", claimId);
		ClaimRequest existingClaim = claimRequestClient.findById(claimId);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("insurancecompany");
			existingClaim.setStatus("approved");
			existingClaim.setStatusMessage("claim is approved by insurance company");
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();
	}

	@Override
	public ClaimRequest revertClaim(long claimId, String statusMessage) {
		log.info("Revert claim by Claim ID: {} ", claimId);
		ClaimRequest existingClaim = claimRequestClient.findById(claimId);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("insurancecompany");
			existingClaim.setStatus("reverted");
			existingClaim.setStatusMessage(statusMessage);
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();
	}

	@Override
	public ClaimRequest rejectClaim(long claimId, String statusMessage) {
		log.info("Reject claim by Claim ID: {} ", claimId);
		ClaimRequest existingClaim = claimRequestClient.findById(claimId);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("insurancecompany");
			existingClaim.setStatus("rejected");
			existingClaim.setStatusMessage(statusMessage);
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();
	}

	@Override
	public List<InsuranceCompanyDTO> getAllICs() {
		List<InsuranceCompany> companies = icRepo.findAll();

		List<InsuranceCompanyDTO> returnedCompanies = new ArrayList<>();
		for (InsuranceCompany companyDTO : companies) {
			returnedCompanies.add(convertToDTO(companyDTO));
		}
		return returnedCompanies;
	}

	@Override
	public ApiResponse<HospitalDTO> getHospitalById(long hospitalId) {
		return hospitalClient.getHospitalById(hospitalId);
	}

	@Override
	public ApiResponse<PatientDTO> getPatientById(long patientId) {
		return patientClient.getPatientById(patientId);
	}

	private InsuranceCompanyDTO convertToDTO(InsuranceCompany company) {
		return new InsuranceCompanyDTO(company.getInsuranceCompId(), company.getInsuranceCompName(),
				company.getInsuranceCompEmail());
	}

	private InsuranceCompany convertToEntity(InsuranceCompanyRegisterDTO insuranceCompanyRegisterDTO) {
		return new InsuranceCompany(null, insuranceCompanyRegisterDTO.getInsuranceCompName(),
				insuranceCompanyRegisterDTO.getInsuranceCompEmail(), null);
	}
}
