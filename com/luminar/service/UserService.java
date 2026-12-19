/**
 * @author: Zeba T A
 * @purpose: Service Interface For User 
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.Optional;

import com.luminar.entity.User;

public interface UserService {

	public Optional<User> fetchByUsername(String username);

	public void changePassword(Long userId, String currentPassword, String newPassword);

}
