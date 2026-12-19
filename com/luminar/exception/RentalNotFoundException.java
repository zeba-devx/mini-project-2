/**
 * @author : Zeba T A
 * @purpose This class is used to handle the exception in Rental management system application
 * @version 1.0
 * @since 2026 
 */
package com.luminar.exception;

public class RentalNotFoundException extends RentalException{

	private static final long serialVersionUID = 1L;
	
	public RentalNotFoundException(String message) {
		super(message);
	}

}
