package com.epicode.sportmatch.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "pitch_managers")
public class PitchManager extends User {

	@Column(name = "business_name", nullable = false, length = 100)
	private String businessName;

	@Column(nullable = false, length = 20)
	private String phone;

	protected PitchManager() {
	}

	public PitchManager(String email, String password, String name, String surname, String businessName, String phone) {
		super(email, password, name, surname);
		this.businessName = businessName;
		this.phone = phone;
	}

	public String getBusinessName() {
		return businessName;
	}

	public void setBusinessName(String businessName) {
		this.businessName = businessName;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}
}
