/**
 * @author: Zeba T A
 * @purpose: CraneOptionDTO class is used to transfer data related to crane options between the client and server.
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.dto;

public class CraneOptionDTO {

	private Long craneId;
	private String craneName;
	private String registrationNumber;
	private Double capacity;
	private Double ratePerDay;

	public CraneOptionDTO(Long craneId, String craneName, String registrationNumber, Double capacity,
			Double ratePerDay) {
		this.craneId = craneId;
		this.craneName = craneName;
		this.registrationNumber = registrationNumber;
		this.capacity = capacity;
		this.ratePerDay = ratePerDay;
	}

	public Long getCraneId() {
		return craneId;
	}

	public void setCraneId(Long craneId) {
		this.craneId = craneId;
	}

	public String getCraneName() {
		return craneName;
	}

	public void setCraneName(String craneName) {
		this.craneName = craneName;
	}

	public String getRegistrationNumber() {
		return registrationNumber;
	}

	public void setRegistrationNumber(String registrationNumber) {
		this.registrationNumber = registrationNumber;
	}

	public Double getCapacity() {
		return capacity;
	}

	public void setCapacity(Double capacity) {
		this.capacity = capacity;
	}

	public Double getRatePerDay() {
		return ratePerDay;
	}

	public void setRatePerDay(Double ratePerDay) {
		this.ratePerDay = ratePerDay;
	}

}
