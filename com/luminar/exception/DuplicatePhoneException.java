/**
 * @author Zeba T A
 * @purpose This class is used to handle the exception in customer management system application
 * @version 1.0
 * @since 2026
 */
package com.luminar.exception;

public class DuplicatePhoneException extends CustomerException {

	private static final long serialVersionUID = 1L;
	
	public DuplicatePhoneException(String message) {
		super(message);
	}

}
