/**
 * @author: Zeba T A
 * @purpose: Service implementation class for Registration
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.luminar.dto.RegistrationForm;
import com.luminar.entity.Customer;
import com.luminar.entity.User;
import com.luminar.exception.DuplicateEmailException;
import com.luminar.exception.UsernameAlreadyExistsException;
import com.luminar.repository.CustomerRepository;
import com.luminar.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class RegistrationServiceImpl implements RegistrationService {
	
	private final CustomerRepository customerRepository;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	// Constructor injection for the required repository

	public RegistrationServiceImpl(CustomerRepository customerRepository, UserRepository userRepository,
			PasswordEncoder passwordEncoder) {
		this.customerRepository = customerRepository;
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}
	
	//==================================================================================================================================================
	
	/**
	 * Registers a new customer by creating and saving the associated
	 * User and Customer entities.
	 * Checks for duplicate usernames and email addresses before registration.
	 * Encodes the password using the configured password encoder and assigns
	 * the default CUSTOMER role to the new user.
	 * Both entities are associated and saved within a single transaction.
	 *
	 * @param registrationForm the form containing user credentials
	 *                          and customer registration details
	 * @throws UsernameAlreadyExistsException if the username is already registered
	 * @throws DuplicateEmailException if the email address is already registered
	 */
	
	@Override
	@Transactional
	public void saveRegistrationDetails(RegistrationForm registrationForm) {
		User user = new User();
		Customer customer=new Customer();
		
		if(userRepository.existsByUsername(registrationForm.getUsername())) {
			throw new UsernameAlreadyExistsException("Username Already Exist");
		}
		
		if(userRepository.existsByUserEmail(registrationForm.getUserEmail())) {
			throw new DuplicateEmailException("Email already exist");
		}
		
		//password encoding
		user.setPassword(passwordEncoder.encode(registrationForm.getPassword()));
		//setting user
		user.setUsername(registrationForm.getUsername());
		user.setUserEmail(registrationForm.getUserEmail());
		user.setRole("ROLE_CUSTOMER");
		user.setEnable(true);
		
		
		//Setting customer details
		customer.setCustomerName(registrationForm.getCustomerName());
		customer.setAddress(registrationForm.getAddress());
		customer.setPhone(registrationForm.getPhone());
		customer.setUser(user);
		
		user.setCustomer(customer);
		
		//saving entities
		customerRepository.save(customer);

		
	}

	

}
