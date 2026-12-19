/**
 * @author : Zeba T A
 * @purpose This class is used to handle the exception in User management system application
 * @version 1.0
 * @since 2026 
 */
package com.luminar.exception;

public class UserNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;
	
	public UserNotFoundException(String message) {
		super(message);
	}

}
