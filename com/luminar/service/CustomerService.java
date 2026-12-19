/**
 * @author: Zeba T A
 * @purpose: Service Interface For Customer
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;

import com.luminar.dto.CustomerEditForm;
import com.luminar.dto.CustomerProfileDTO;
import com.luminar.entity.Customer;

public interface CustomerService {

	public long getTotalCustomers();

	public List<Customer> getAllCustomers();

	public Customer getCustomerById(Long id);

	public void updateCustomerDetails(Long id, CustomerEditForm form);

	public void deactivateCustomer(Long id);

	public void activateCustomer(Long id);

	public Customer getCustomerByUserId(Long userId);

	public void updateCustomerProfile(Long customerId, CustomerProfileDTO profileDTO);
}
