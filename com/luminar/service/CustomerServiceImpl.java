/**
 * @author: Zeba T A
 * @purpose: Service implementation class for Customer
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.luminar.dto.CustomerEditForm;
import com.luminar.dto.CustomerProfileDTO;
import com.luminar.entity.Customer;
import com.luminar.entity.User;
import com.luminar.exception.CustomerException;
import com.luminar.exception.CustomerNotFoundException;
import com.luminar.exception.DuplicateEmailException;
import com.luminar.exception.DuplicatePhoneException;
import com.luminar.exception.UserNotFoundException;
import com.luminar.exception.UsernameAlreadyExistsException;
import com.luminar.repository.CustomerRepository;
import com.luminar.repository.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class CustomerServiceImpl implements CustomerService {

	private final CustomerRepository customerRepository;
	private final UserRepository repository;

	// Constructor injection for the required repository
	
	public CustomerServiceImpl(CustomerRepository customerRepository, UserRepository repository) {
		this.customerRepository = customerRepository;
		this.repository = repository;
	}

	//======================================================================================================================================================

	/**
	 * Retrieves the total number of customers registered in the system.
	 *
	 * @return total number of customers
	 */

	@Override
	public long getTotalCustomers() {
		return customerRepository.count();
	}
	
	//======================================================================================================================================================

	/**
	 * Retrieves all customer records from the database.
	 *
	 * @return list of all customers
	 */

	@Override
	public List<Customer> getAllCustomers() {
		return customerRepository.findAll();
	}

	//======================================================================================================================================================

	/**
	 * Retrieves customer details using the customer ID.
	 *
	 * @param id the ID of the customer
	 * @return the customer associated with the given ID
	 * @throws CustomerNotFoundException if no customer exists with the specified ID
	 */
	@Override
	public Customer getCustomerById(Long id) {
		return customerRepository.findById(id).orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));
	}

	//======================================================================================================================================================

	/**
	 * Updates the details of an existing customer and the associated user account.
	 * Validates email, username, and phone number uniqueness before updating.
	 * All changes are performed within a single transaction.
	 *
	 * @param id the ID of the customer to be updated
	 * @param registrationForm the form containing the updated customer and user details
	 * @throws CustomerNotFoundException if the customer does not exist
	 * @throws DuplicateEmailException if the email is already registered with another user
	 * @throws UsernameAlreadyExistsException if the username is already taken by another user
	 * @throws DuplicatePhoneException if the phone number is already registered with another customer
	 */
	@Override
	@Transactional
	public void updateCustomerDetails(Long id, CustomerEditForm registrationForm) {
		Customer exisCustomer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

		User exisUser = exisCustomer.getUser();

		if (repository.existsByUserEmailAndUserIdNot(registrationForm.getUserEmail(), exisUser.getUserId())) {
			throw new DuplicateEmailException("Duplicate Email");

		}
		if (repository.existsByUsernameAndUserIdNot(registrationForm.getUsername(), exisUser.getUserId())) {
			throw new UsernameAlreadyExistsException("UserName Exists");
		}
		if (customerRepository.existsByPhoneAndCustomerIdNot(registrationForm.getPhone(), id)) {
			throw new DuplicatePhoneException("Phone Number Exists");
		}

		exisCustomer.setCustomerName(registrationForm.getCustomerName());
		exisCustomer.setAddress(registrationForm.getAddress());
		exisCustomer.setPhone(registrationForm.getPhone());

		exisUser.setUsername(registrationForm.getUsername());
		exisUser.setUserEmail(registrationForm.getUserEmail());

		exisCustomer.setUser(exisUser);

		customerRepository.save(exisCustomer);

	}

	//======================================================================================================================================================

	/**
	 * Deactivates a customer account by disabling the associated user account.
	 * The customer record is retained in the database.
	 * All changes are performed within a transaction.
	 *
	 * @param id the ID of the customer to be deactivated
	 * @throws CustomerNotFoundException if the customer does not exist
	 * @throws UserNotFoundException if the customer has no associated user account
	 */
	
	@Override
	@Transactional
	public void deactivateCustomer(Long id) {
		Customer exisCustomer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

		User exisUser = exisCustomer.getUser();

		if (exisUser == null) {
			throw new UserNotFoundException("User Not Found");
		}

		exisUser.setEnable(false);

	}

	//======================================================================================================================================================

	/**
	 * Activates a previously deactivated customer account by enabling
	 * the associated user account.
	 * All changes are performed within a transaction.
	 *
	 * @param id the ID of the customer to be activated
	 * @throws CustomerNotFoundException if the customer does not exist
	 * @throws UserNotFoundException if the customer has no associated user account
	 */
	
	@Override
	@Transactional
	public void activateCustomer(Long id) {
		Customer exisCustomer = customerRepository.findById(id)
				.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

		User exisUser = exisCustomer.getUser();

		if (exisUser == null) {
			throw new UserNotFoundException("User Not Found");
		}

		exisUser.setEnable(true);

	}

	//======================================================================================================================================================

	/**
	 * Retrieves customer details using the associated user account ID.
	 *
	 * @param userId the ID of the associated user account
	 * @return the customer linked to the specified user account
	 * @throws CustomerNotFoundException if no customer is associated with the given user ID
	 */
	@Override
	public Customer getCustomerByUserId(Long userId) {
		return customerRepository.findByUser_UserId(userId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));
	}

	//======================================================================================================================================================

	/**
	 * Updates the profile details of an existing customer.
	 * Validates the associated user account and checks email uniqueness
	 * before updating customer and user information.
	 * All changes are performed within a single transaction.
	 *
	 * @param customerId the ID of the customer whose profile is being updated
	 * @param profileDTO the DTO containing the updated profile details
	 * @throws CustomerNotFoundException if the customer does not exist
	 * @throws CustomerException if the associated user account is missing
	 *                           or the email is already registered
	 */
	@Override
	@Transactional
	public void updateCustomerProfile(Long customerId, CustomerProfileDTO profileDTO) {

		// Retrieve customer
		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

		// Retrieve associated User
		User user = customer.getUser();

		if (user == null) {
			throw new CustomerException("User account not found for this customer");
		}

		// Normalize email
		String email = profileDTO.getUserEmail().trim();

		// Check whether email belongs to another user
		boolean emailExists = repository.existsByUserEmailAndUserIdNot(email, user.getUserId());

		if (emailExists) {
			throw new CustomerException("This email address is already registered");
		}

		// Update Customer details
		customer.setCustomerName(profileDTO.getCustomerName().trim());
		customer.setAddress(profileDTO.getAddress().trim());
		customer.setPhone(profileDTO.getPhone().trim());

		// Update User details
		user.setUserEmail(email);
	}

}
