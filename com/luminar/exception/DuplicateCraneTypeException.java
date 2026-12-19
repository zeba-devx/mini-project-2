/**
 * @author Zeba T A
 * @purpose This class is used to handle the exception in crane management system application
 * @version 1.0
 * @since 2026
 */
package com.luminar.exception;

public class DuplicateCraneTypeException extends RuntimeException {


	private static final long serialVersionUID = 1L;
	
	public DuplicateCraneTypeException(String message) {
		super(message);
	}

}
