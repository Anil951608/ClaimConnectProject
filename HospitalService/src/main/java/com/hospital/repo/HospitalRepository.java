package com.hospital.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.hospital.entity.Hospital;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {

	Optional<Hospital> findByHospitalEmail(String email);

	@Query("select h from Hospital h where h.hospitalEmail=?1")
	Hospital findHospitalByEmail(String email);

}
