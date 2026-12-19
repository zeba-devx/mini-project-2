/**
 * @author Zeba T A
 * @purpose: Entity class for Customer
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "customer")
public class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "customer_id")
	private Long customerId;

	@NotBlank(message="Customer Name Required")
	@Column(name = "customer_name",nullable=false)
	private String customerName;

	@NotBlank(message="Address is Required")
	@Column(name = "customer_address",nullable=false)
	private String address;

	@NotBlank(message="Phone Number is Required")
	@Pattern(
		    regexp = "^[6-9][0-9]{9}$",
		    message = "Enter a valid 10-digit mobile number"
		)
	@Column(name = "customer_phone",nullable=false,unique=true)
	private String phone;

	@OneToMany(mappedBy = "customer")
	private List<Rental> rentals = new ArrayList<>();

	@OneToOne(cascade=CascadeType.PERSIST)
	@JoinColumn(name = "user_id", unique = true)
	private User user;

	public Customer() {

	}

	public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public String getCustomerName() {
		return customerName;
	}

	public void setCustomerName(String customerName) {
		this.customerName = customerName;
	}

	public String getAddress() {
		return address;
	}

	public void setAddress(String address) {
		this.address = address;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public List<Rental> getRentals() {
		return rentals;
	}

	public void setRentals(List<Rental> rentals) {
		this.rentals = rentals;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

}
