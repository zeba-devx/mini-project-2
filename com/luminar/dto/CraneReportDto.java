/**
 * @author: Zeba T A
 * @purpose: CraneReportDto class is used to transfer data related to crane reports between the client and server.
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.dto;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

import com.luminar.entity.Crane;

public class CraneReportDto {
	private Long craneId;
	private String craneName;
	private String registrationNumber;
	private String craneTypeName;
	private String craneStatus;

	private long totalBookings;
	private long totalRentalDays;
	private BigDecimal totalRentalValue = BigDecimal.ZERO;

	private final Set<Long> countedRentalIds = new HashSet<>();

	public CraneReportDto(Crane crane) {

		this.craneId = crane.getCraneId();
		this.craneName = crane.getCraneName();
		this.registrationNumber = crane.getRegistrationNumber();

		this.craneTypeName = crane.getCraneType() != null ? crane.getCraneType().getTypeName() : "N/A";

		this.craneStatus = crane.getCraneStatus();
	}

	public void addRental(Long rentalId, long rentalDays, BigDecimal rentalValue) {

		if (countedRentalIds.add(rentalId)) {
			totalBookings++;
		}

		totalRentalDays += rentalDays;

		totalRentalValue = totalRentalValue.add(rentalValue);
	}

	public Long getCraneId() {
		return craneId;
	}

	public String getCraneName() {
		return craneName;
	}

	public String getRegistrationNumber() {
		return registrationNumber;
	}

	public String getCraneTypeName() {
		return craneTypeName;
	}

	public String getCraneStatus() {
		return craneStatus;
	}

	public long getTotalBookings() {
		return totalBookings;
	}

	public long getTotalRentalDays() {
		return totalRentalDays;
	}

	public BigDecimal getTotalRentalValue() {
		return totalRentalValue;
	}

}
