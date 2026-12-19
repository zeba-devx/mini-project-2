/**
 * @author: Zeba T A
 * @purpose: RegistrationForm class is used to transfer data related to user registration between the client and server.
 * @version: 1.0
 * @since: 2026
 */

package com.luminar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegistrationForm {

	@NotBlank(message="Username required")
	@Size(min=4,message="Username must contain at least 4 characters")
	private String username;
	
	@NotBlank(message = "Password is required")
	@Size(min = 6, message = "Password must contain at least 6 characters")
	private String password;
	
	@NotBlank(message = "Email is required")
	@Email(message = "Enter a valid email address")
	private String userEmail;

	@NotBlank(message="Customer name is required")
	private String customerName;
	
	@NotBlank(message="Address is required")
	private String address;
	
	@NotBlank(message="Phone number is required")
	@Pattern(
			regexp="[6-9][0-9]{9}$",
			message="Enter a valid 10 digit Phone number")
	private String phone;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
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

}
