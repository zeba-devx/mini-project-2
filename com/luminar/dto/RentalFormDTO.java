/**
 * @author: Zeba T A
 * @purpose: RentalFormDTO class is used to transfer data related to rental form between the client and server.
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public class RentalFormDTO {

	@NotNull(message = "Please select a customer")
	private Long customerId;

	@NotNull(message = "Start date is required")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate startDate;

	@NotNull(message = "End date is required")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate endDate;

	@NotEmpty(message = "Please select at least one crane")
	private List<Long> craneIds = new ArrayList<>();

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public List<Long> getCraneIds() {
		return craneIds;
	}

	public void setCraneIds(List<Long> craneIds) {
		this.craneIds = craneIds;
	}

	
	

}
