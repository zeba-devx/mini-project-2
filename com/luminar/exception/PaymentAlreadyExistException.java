package com.luminar.exception;

public class PaymentAlreadyExistException extends PaymentException {

	private static final long serialVersionUID = 1L;
	
	public PaymentAlreadyExistException(String message) {
		super(message);
	}

}
