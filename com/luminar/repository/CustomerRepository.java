/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for Customer 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luminar.entity.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
	
	boolean existsByPhoneAndCustomerIdNot(String phone,Long customerId);
	
	Optional<Customer> findByUser_UserId(Long userId);

}
