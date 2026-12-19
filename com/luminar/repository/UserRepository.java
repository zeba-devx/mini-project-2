/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for User 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.luminar.entity.Customer;
import com.luminar.entity.User;

public interface UserRepository extends JpaRepository<User, Long>{

	Optional<User> findByUsername(String username);
	
	boolean existsByUsername(String username);
	
	boolean existsByUserEmail(String userEmail);
	
	Optional<User> findByCustomer(Customer exisCustomer);
	
	boolean existsByUserEmailAndUserIdNot(String userEmail,Long userId);
	
	boolean existsByUsernameAndUserIdNot(String userEmail,Long userId);
}
