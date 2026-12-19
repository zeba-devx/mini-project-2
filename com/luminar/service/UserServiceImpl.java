/**
 * @author: Zeba T A
 * @purpose: Service implementation class for User
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luminar.entity.User;
import com.luminar.exception.PasswordChangeException;
import com.luminar.exception.UserNotFoundException;
import com.luminar.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	// Constructor injection for the required repository

	public UserServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	//============================================================================================================================================

	/**
	 * Retrieves a user by their username.
	 *
	 * @param username the username to search for
	 * @return an Optional containing the user if found, or an empty Optional otherwise
	 */
	
	@Override
	public Optional<User> fetchByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	//============================================================================================================================================

	/**
	 * Changes a user's password after verifying the current password.
	 * Validates that the new password is different from the existing password,
	 * encodes it using the password encoder, and saves the updated user.
	 *
	 * @param userId the ID of the user whose password is to be changed
	 * @param currentPassword the user's current password for verification
	 * @param newPassword the new password to be encoded and saved
	 * @throws UserNotFoundException if no user exists with the given ID
	 * @throws PasswordChangeException if the current password is incorrect
	 * or the new password matches the existing password
	 */
	
	@Override
	@Transactional
	public void changePassword(Long userId, String currentPassword, String newPassword) {

		User user = userRepository.findById(userId).orElseThrow(() -> new UserNotFoundException("User not found"));

		// Verify current password
		if (!passwordEncoder.matches(currentPassword, user.getPassword())) {

			throw new PasswordChangeException("Current password is incorrect");
		}

		// Prevent reusing the current password
		if (passwordEncoder.matches(newPassword, user.getPassword())) {

			throw new PasswordChangeException("New password must be different from current password");
		}

		// Encode and update new password
		user.setPassword(passwordEncoder.encode(newPassword));

		userRepository.save(user);
	}
}
