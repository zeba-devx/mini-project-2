/**
 * @author Zeba T A
 * @purpose: Entity class for Rental
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
@Table(name = "rentals")
public class Rental {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "rental_id")
	private Long rentalId;

	@ManyToOne
	@JoinColumn(name = "customer_id", nullable = false)
	private Customer customer;

	@NotNull(message="Start Date is Required")
	@Column(name = "start_date",nullable=false)
	private LocalDate startDate;

	@NotNull(message="End Date is Required")
	@Column(name = "end_date",nullable=false)
	private LocalDate endDate;

	@NotNull(message = "Total amount is required")
	@Positive(message = "Total amount must be greater than zero")
	@Column(name = "total_amount",nullable=false)
	private BigDecimal totalAmount;

	@NotBlank(message="Status required")
	@Column(name = "rental_status",nullable=false)
	private String rentalStatus;
	
	@OneToOne(mappedBy = "rental")
	private Payment payment;
	
	@OneToMany(mappedBy = "rental",
	           cascade = CascadeType.ALL,
	           orphanRemoval = true)
	private List<RentalItem> rentalItems = new ArrayList<>();

	public Rental() {

	}

	public Long getRentalId() {
		return rentalId;
	}

	public void setRentalId(Long rentalId) {
		this.rentalId = rentalId;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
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

	public BigDecimal getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

	public String getRentalStatus() {
		return rentalStatus;
	}

	public void setRentalStatus(String rentalStatus) {
		this.rentalStatus = rentalStatus;
	}

	public Payment getPayment() {
		return payment;
	}

	public void setPayment(Payment payment) {
		this.payment = payment;
	}

	public List<RentalItem> getRentalItems() {
		return rentalItems;
	}

	public void setRentalItems(List<RentalItem> rentalItems) {
		this.rentalItems = rentalItems;
	}

	
}
