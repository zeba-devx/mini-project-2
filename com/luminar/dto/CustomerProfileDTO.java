/**
 * @author: Zeba T A
 * @purpose: CustomerProfileDTO class is used to transfer data related to customer profile between the client and server.
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class CustomerProfileDTO {

	@NotBlank(message = "Customer name is required")
	@Size(max = 100, message = "Name cannot exceed 100 characters")
	private String customerName;

	@NotBlank(message = "Address is required")
	@Size(max = 255, message = "Address cannot exceed 255 characters")
	private String address;

	@NotBlank(message = "Phone number is required")
	@Pattern(regexp = "^[6-9][0-9]{9}$", message = "Enter a valid 10-digit phone number")
	private String phone;

	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email address")
	private String userEmail;

	// Getters and Setters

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

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}
}
