/**
 * @author : Zeba T A
 * @purpose Custom implementation of Spring Security's UserDetailsService.Retrieves user details from the database using the username during authentication and returns a CustomerUserDetails object containing
 * 			the user's credentials, roles and account information.
 * @version 1.0
 * @since 2026 
 */

package com.luminar.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.luminar.entity.User;
import com.luminar.service.UserService;

@Service
public class CustomerUserDetailsService implements UserDetailsService {
	
	private final UserService userService;
	
	// Constructor injection for the required services
	
	public CustomerUserDetailsService(UserService userService) {
		this.userService = userService;
	}

	/**
	 * Loads user details from the database using the provided username.
	 *
	 * Retrieves the User entity through UserService and converts it into
	 * a CustomerUserDetails object for Spring Security authentication.
	 *
	 * @param username the username entered during login
	 * @return CustomerUserDetails containing the user's credentials and authorities
	 * @throws UsernameNotFoundException if the user does not exist
	 */

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		User user=userService.fetchByUsername(username).orElseThrow(()->new UsernameNotFoundException("User not found"));
		
		return new CustomerUserDetails(user);
		
		
	}

}
