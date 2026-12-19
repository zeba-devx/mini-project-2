/**
 * @author: Zeba T A
 * @purpose: Entity class for Crane
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "cranes")
public class Crane {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "crane_id")
	private Long craneId;

	@NotBlank(message = "Crane name is required")
	@Size(min = 3, message = "Crane name must have altest 3 characters")
	@Column(name = "crane_name", nullable = false)
	private String craneName;

	@NotBlank(message = "Registration Number is required")
	@Column(name = "registration_number", nullable = false, unique = true)
	private String registrationNumber;

	@NotNull(message = "Crane type is required")
	@ManyToOne
	@JoinColumn(name = "type_id")
	private CraneType craneType;

	@NotNull(message = "Capacity is required")
	@Positive(message = "capacity must be greater than zero")
	@Column(name = "crane_capacity", nullable = false)
	private Double capacity;

	@NotNull(message = "Rate is required")
	@Positive(message = "Rate must be greater than zero")
	@Column(name = "rate_per_day", nullable = false)
	private Double ratePerDay;

	@NotBlank(message = "Status is required")
	@Column(name = "crane_status", nullable = false)
	private String craneStatus;

	public Crane() {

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

	public CraneType getCraneType() {
		return craneType;
	}

	public void setCraneType(CraneType craneType) {
		this.craneType = craneType;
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

	public String getCraneStatus() {
		return craneStatus;
	}

	public void setCraneStatus(String craneStatus) {
		this.craneStatus = craneStatus;
	}

}
