package com.claimrequest.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import lombok.Data;

@Data
@Entity
public class ClaimRequest {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;

	@Lob
	private String synopsis;
	private double price;
	private long patientId;
	private long hospitalId;
	private long insuranceCompanyId;
	private String status;

	@Lob
	private String statusMessage;
	private String lastUpdatedBy;

}
