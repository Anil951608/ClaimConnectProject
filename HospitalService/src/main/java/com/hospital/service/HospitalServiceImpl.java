package com.hospital.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.hospital.dto.ApiResponse;
import com.hospital.dto.HospitalDTO;
import com.hospital.dto.HospitalLoginDTO;
import com.hospital.dto.HospitalPasswordDTO;
import com.hospital.dto.HospitalRequestDTO;
import com.hospital.dto.InsuranceCompanyDTO;
import com.hospital.dto.PatientDTO;
import com.hospital.entity.ClaimRequest;
import com.hospital.entity.Hospital;
import com.hospital.exception.InvalidCredentialsException;
import com.hospital.exception.ResourceNotFoundException;
import com.hospital.exception.UnauthorizedAccessException;
import com.hospital.repo.HospitalRepository;
import com.hospital.utils.JwtUtils;

@Service
public class HospitalServiceImpl implements HospitalService {

	private static final Logger log = LoggerFactory.getLogger(HospitalServiceImpl.class);

	private final PasswordEncoder passwordEncoder;
	private final HospitalRepository hospitalRepository;
	private final AuthenticationManager authenticationManager;
	private final JwtUtils jwtUtils;
	private final ClaimRequestClient claimRequestClient;
	private final PatientClient patientClient;
	private final InsuranceCompClient insuranceCompClient;

	public HospitalServiceImpl(HospitalRepository hospitalRepository, PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager, JwtUtils jwtUtils, ClaimRequestClient claimRequestClient,
			PatientClient patientClient, InsuranceCompClient insuranceCompClient) {
		this.passwordEncoder = passwordEncoder;
		this.hospitalRepository = hospitalRepository;
		this.authenticationManager = authenticationManager;
		this.jwtUtils = jwtUtils;
		this.claimRequestClient = claimRequestClient;
		this.patientClient = patientClient;
		this.insuranceCompClient = insuranceCompClient;
	}

	/**
	 *
	 */
	@Override
	public HospitalDTO registerHospital(HospitalRequestDTO hospitalRequestDTO) {
		log.info("Registering Hospital{} ", hospitalRequestDTO.getHospitalName());
		Hospital hospital = convertToEntity(hospitalRequestDTO);
		hospital.setHospitalPwd(passwordEncoder.encode(hospitalRequestDTO.getHospitalPwd()));
		Hospital savedHospital = hospitalRepository.save(hospital);
		return convertToDTO(savedHospital);
	}

	@Override
	public String authenticationAndGetToken(HospitalLoginDTO hospitalLoginDTO) {
		log.info("Login and Get Token Hospital{} ", hospitalLoginDTO.getHospitalEmail());
		Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
				hospitalLoginDTO.getHospitalEmail(), hospitalLoginDTO.getHospitalPwd()));

		if (authenticate.isAuthenticated()) {

			Hospital foundUser = hospitalRepository.findByHospitalEmail(hospitalLoginDTO.getHospitalEmail())
					.orElseThrow(() -> new UsernameNotFoundException("User not Exist"));

			return jwtUtils.generateToken(foundUser.getHospitalEmail(), foundUser.getHospitalId(), "Hospital");
		} else {
			throw new UsernameNotFoundException("Invalid User Request");
		}

	}

	@Override
	public HospitalDTO getHospitalById(Long id) {
		log.info("Fetchig Hospital with id: {} ", id);
		Hospital hospital = hospitalRepository.findById(id).orElseThrow(ResourceNotFoundException::new);
		return convertToDTO(hospital);
	}

	@Override
	public HospitalDTO updatePassword(long id, HospitalPasswordDTO hospitalPasswordDTO) {

		log.info("updating hospital password with id:{} ", id);
		Hospital existingHospital = hospitalRepository.findById(id).orElse(null);
		if (existingHospital == null) {
			throw new ResourceNotFoundException();
		} else {
			if (passwordEncoder.matches(hospitalPasswordDTO.getOldHospitalPwd(), existingHospital.getHospitalPwd())) {
				existingHospital.setHospitalPwd(passwordEncoder.encode(hospitalPasswordDTO.getNewHospitalPwd()));
				Hospital updatehospital = hospitalRepository.save(existingHospital);
				return convertToDTO(updatehospital);
			} else {
				throw new InvalidCredentialsException();
			}
		}

	}

	@Override
	public void deleteHospital(Long id) {
		log.info("Delete Hospital by id:{} ", id);
		Hospital hospital = hospitalRepository.findById(id).orElse(null);
		if (hospital == null && !hospitalRepository.existsById(id)) {
			throw new ResourceNotFoundException();
		}
		if (hospital.getHospitalEmail().equals(currentLoggedInUsername())) {
			hospitalRepository.deleteById(id);
		} else {
			throw new UnauthorizedAccessException("you're are not authorized to perform this task");
		}
	}

	@Override
	public HospitalDTO loginHospital(HospitalLoginDTO hospitalLoginDTO) {

		Hospital hospital = hospitalRepository.findHospitalByEmail(hospitalLoginDTO.getHospitalEmail());
		if (hospital != null && passwordEncoder.matches(hospitalLoginDTO.getHospitalPwd(), hospital.getHospitalPwd())) {
			log.info("login Hospital by email&password: {} ", hospitalLoginDTO.getHospitalEmail());
			return convertToDTO(hospital);
		}
		throw new ResourceNotFoundException("Invalid email or password");
	}

	@Override
	public ClaimRequest generateClaimRequest(ClaimRequest claimRequest, long hospitalId) {
		log.info("Generating Claim for Patient id: {} ", claimRequest.getPatientId());
		claimRequest.setHospitalId(hospitalId);
		claimRequest.setLastUpdatedBy("hospital");
		claimRequest.setStatus("pending");
		claimRequest.setStatusMessage("Sent For Patient Approval");
		return claimRequestClient.save(claimRequest);
	}

	@Override
	public ClaimRequest updateClaimRequest(ClaimRequest claimRequest) {
		log.info("Updating Claim with id: {} ", claimRequest.getId());
		claimRequest.setLastUpdatedBy("hospital");
		claimRequest.setStatus("pending");
		claimRequest.setStatusMessage("Sent For Patient Approval");
		return claimRequestClient.save(claimRequest);
	}

	@Override
	public List<ClaimRequest> getClaimsByHospitalId(long hospitalId) {
		log.info("Fetching Claims by Hospital ID: {} ", hospitalId);
		Hospital existingHospital = hospitalRepository.findById(hospitalId).orElse(null);
		if (existingHospital != null) {
			return claimRequestClient.getClaimsByHospitalId(hospitalId);
		}
		throw new ResourceNotFoundException();
	}

	@Override
	public ApiResponse<PatientDTO> getPatientByEmail(String email) {
		return patientClient.getPatientByEmail(email);
	}

	@Override
	public ApiResponse<PatientDTO> getPatientById(long patientId) {
		return patientClient.getPatientById(patientId);
	}

	@Override
	public ApiResponse<InsuranceCompanyDTO> getIcById(long insuranceCompId) {
		return insuranceCompClient.getIcById(insuranceCompId);
	}

	/**
	 * Gives the current Username
	 * 
	 * @return current logged/jwtToken username
	 */
	private String currentLoggedInUsername() {
		return SecurityContextHolder.getContext().getAuthentication().getName();
	}

	private HospitalDTO convertToDTO(Hospital hospital) {
		return new HospitalDTO(hospital.getHospitalId(), hospital.getHospitalName(), hospital.getHospitalEmail());
	}

	private Hospital convertToEntity(HospitalRequestDTO hospitalRequestDTO) {
		return new Hospital(null, hospitalRequestDTO.getHospitalName(), hospitalRequestDTO.getHospitalEmail(), null);
	}

}
