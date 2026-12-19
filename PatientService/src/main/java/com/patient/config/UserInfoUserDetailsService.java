package com.patient.config;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.patient.entity.Patient;
import com.patient.repo.PatientRepository;

@Service
public class UserInfoUserDetailsService implements UserDetailsService {

	private final PatientRepository patientRepository;

	public UserInfoUserDetailsService(PatientRepository patientRepository) {
		this.patientRepository = patientRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<Patient> patientInfo = patientRepository.findByPatientEmail(username);
		return patientInfo.map(UserInfoUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("user not found" + username));
	}

}
