package com.hospital.config;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.hospital.entity.Hospital;
import com.hospital.repo.HospitalRepository;

@Service
public class UserInfoUserDetailsService implements UserDetailsService {

	private final HospitalRepository hospitalRepository;

	public UserInfoUserDetailsService(HospitalRepository hospitalRepository) {
		this.hospitalRepository = hospitalRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<Hospital> userInfo = hospitalRepository.findByHospitalEmail(username);
		return userInfo.map(UserInfoUserDetails::new)
				.orElseThrow(() -> new UsernameNotFoundException("User Not Found " + username));
	}

}
