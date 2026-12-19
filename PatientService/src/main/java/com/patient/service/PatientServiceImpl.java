package com.patient.service;

import com.patient.utils.JwtUtils;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.patient.dto.ApiResponse;
import com.patient.dto.HospitalDTO;
import com.patient.dto.InsuranceCompanyDTO;
import com.patient.dto.PatientDTO;
import com.patient.dto.PatientPasswordDTO;
import com.patient.dto.PatientRegisterDTO;
import com.patient.dto.patientLoginDTO;
import com.patient.entity.ClaimRequest;
import com.patient.entity.Patient;
import com.patient.exception.ClaimNotFoundException;
import com.patient.exception.InvalidCredentialsException;
import com.patient.exception.ResourceNotFoundException;
import com.patient.repo.PatientRepository;

@Service
public class PatientServiceImpl implements PatientService {

	private static final Logger log = LoggerFactory.getLogger(PatientServiceImpl.class);

	private final PatientRepository patientRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;
	private final ClaimRequestClient claimRequestClient;
	private final HospitalClient hospitalClient;
	private final InsuranceCompClient insuranceCompClient;

	public PatientServiceImpl(PatientRepository patientRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils,
			AuthenticationManager authenticationManager, ClaimRequestClient claimRequestClient,
			InsuranceCompClient insuranceCompClient, HospitalClient hospitalClient) {
		this.patientRepository = patientRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtils = jwtUtils;
		this.authenticationManager = authenticationManager;
		this.claimRequestClient = claimRequestClient;
		this.hospitalClient = hospitalClient;
		this.insuranceCompClient = insuranceCompClient;
	}

	@Override
	public PatientDTO registerPatient(PatientRegisterDTO patientDTO) {
		log.info("Register Patient: {} ", patientDTO.getPatientName());
		Patient patient = convertToEntity(patientDTO);
		patient.setPatientPassword(passwordEncoder.encode(patientDTO.getPatientPassword()));
		Patient savedPatient = patientRepository.save(patient);
		return convetToDTO(savedPatient);
	}

	@Override
	public String authenticateAndGenerateToken(patientLoginDTO patientLoginDTO) {
		log.info("Generating Token for Patient email : {} ", patientLoginDTO.getPatientEmail());
		Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				patientLoginDTO.getPatientEmail(), patientLoginDTO.getPatientPassword()));

		if (authentication.isAuthenticated()) {
			Patient patient = patientRepository.findByPatientEmail(patientLoginDTO.getPatientEmail())
					.orElseThrow(() -> new UsernameNotFoundException("User Not Found"));
			return jwtUtils.generateToken(patient.getPatientEmail(), patient.getPatientId(), "Patient");

		} else {
			throw new UsernameNotFoundException("Invalid User Request");
		}
	}

	@Override
	public PatientDTO getPatientById(long patientId) {
		log.info("Fetching Patient By Id: {} ", patientId);
		Patient patient = patientRepository.findById(patientId).orElseThrow(ResourceNotFoundException::new);
		return convetToDTO(patient);
	}

	@Override
	public PatientDTO getPatientByEmail(String email) {
		Patient patient = patientRepository.findByPatientEmail(email).orElse(null);
		if (patient != null) {
			log.info("Patient Found with Email: {} ", email);
			return convetToDTO(patient);
		}
		throw new ResourceNotFoundException("Invalid Email");
	}

	@Override
	public PatientDTO updatePassword(long id, PatientPasswordDTO patientPasswordDTO) {
		log.info("Updating Patient Password with id: {} ", id);
		Patient patient = patientRepository.findById(id).orElse(null);
		if (patient == null) {
			throw new ResourceNotFoundException();
		} else {
			if (passwordEncoder.matches(patientPasswordDTO.getOldPatientPassword(), patient.getPatientPassword())) {
				patient.setPatientPassword(passwordEncoder.encode(patientPasswordDTO.getNewPatientPassword()));
				Patient updatedPatient = patientRepository.save(patient);
				return convetToDTO(updatedPatient);
			} else {
				throw new InvalidCredentialsException();
			}
		}
	}

	@Override
	public void deletePatient(long id) {
		log.info("deleting Patient with id: {} ", id);
		if (!patientRepository.existsById(id)) {
			throw new ResourceNotFoundException();
		}
		patientRepository.deleteById(id);
	}

	@Override
	public PatientDTO loginPatient(String email, String password) {
		Patient patient = patientRepository.findByPatientEmail(email).orElse(null);
		if (patient != null && passwordEncoder.matches(password, patient.getPatientPassword())) {
			log.info("Login successful for email: {} ", email);
			return convetToDTO(patient);
		}
		throw new ResourceNotFoundException("Invalid Email or Password");
	}

	@Override
	public List<ClaimRequest> getClaimsByPatientId(long patientId) {
		log.info("Fetching Claims by Patient Id: {} ", patientId);
		Patient existingPatient = patientRepository.findById(patientId).orElse(null);
		if (existingPatient != null) {
			return claimRequestClient.getClaimsByPatientId(patientId);
		}
		throw new ResourceNotFoundException();
	}

	@Override
	public ClaimRequest acceptClaim(long id) {
		log.info("Accepting Claim with id:{} ", id);
		ClaimRequest existingClaim = claimRequestClient.findById(id);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("patient");
			existingClaim.setStatus("accepted");
			existingClaim.setStatusMessage("Forwarded to Insurance Provider");
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();

	}

	@Override
	public ClaimRequest revertClaim(long id, String statusMessage) {
		log.info("Reverting Claim with id:{} ", id);
		ClaimRequest existingClaim = claimRequestClient.findById(id);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("patient");
			existingClaim.setStatus("reverted");
			existingClaim.setStatusMessage(statusMessage);
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();

	}

	@Override
	public ClaimRequest rejectClaim(long id, String statusMessage) {
		log.info("Rejecting Claim with id:{} ", id);
		ClaimRequest existingClaim = claimRequestClient.findById(id);
		if (existingClaim != null) {
			existingClaim.setLastUpdatedBy("patient");
			existingClaim.setStatus("Rejected");
			existingClaim.setStatusMessage(statusMessage);
			return claimRequestClient.save(existingClaim);
		}
		throw new ClaimNotFoundException();
	}

	@Override
	public ApiResponse<HospitalDTO> getHospitalById(long hospitalId) {
		return hospitalClient.getHospitalById(hospitalId);
	}

	@Override
	public ApiResponse<InsuranceCompanyDTO> getIcById(long insuranceCompId) {
		return insuranceCompClient.getIcById(insuranceCompId);
	}

	private PatientDTO convetToDTO(Patient patient) {
		return new PatientDTO(patient.getPatientId(), patient.getPatientName(), patient.getPatientEmail(),
				patient.getInsuranceCompanyId());
	}

	private Patient convertToEntity(PatientRegisterDTO patient) {
		return new Patient(null, patient.getPatientName(), patient.getPatientEmail(), null,
				patient.getInsuranceCompanyId());
	}

}
