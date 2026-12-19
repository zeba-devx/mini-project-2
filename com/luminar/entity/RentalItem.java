/**
 * @author Zeba T A
 * @purpose: Entity class for RentalItem
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "rental_items")
public class RentalItem {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "rental_item_id")
	private Long rentalItemId;

	@ManyToOne
	@JoinColumn(name = "rental_id", nullable = false)
	private Rental rental;

	@ManyToOne
	@JoinColumn(name = "crane_id", nullable = false)
	private Crane crane;

	@Column(name = "rate_per_day", nullable = false)
	private BigDecimal ratePerDay;

	@Column(name = "total_amount", nullable = false)
	private BigDecimal totalAmount;

	
	public RentalItem() {

	}

	public Long getRentalItemId() {
		return rentalItemId;
	}

	public void setRentalItemId(Long rentalItemId) {
		this.rentalItemId = rentalItemId;
	}

	public Rental getRental() {
		return rental;
	}

	public void setRental(Rental rental) {
		this.rental = rental;
	}

	public Crane getCrane() {
		return crane;
	}

	public void setCrane(Crane crane) {
		this.crane = crane;
	}

	public BigDecimal getRatePerDay() {
		return ratePerDay;
	}

	public void setRatePerDay(BigDecimal ratePerDay) {
		this.ratePerDay = ratePerDay;
	}

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

}
