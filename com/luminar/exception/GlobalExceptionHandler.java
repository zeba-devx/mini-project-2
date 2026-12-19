/**
 * @author Zeba T A
 * @purpose This class is used to handle the Global Exception 
 * @version 1.0
 * @since 2026
 */
package com.luminar.exception;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler({ UserNotFoundException.class, 
					CustomerNotFoundException.class, 
					RentalNotFoundException.class,
					CraneNotFoundException.class,
					CraneTypeNotFoundException.class })
	@ResponseStatus(HttpStatus.NOT_FOUND)
	public String handleNotFound(RuntimeException e, Model model) {

		model.addAttribute("errormessage", e.getMessage());
		return "common/error";
	}

	@ExceptionHandler({ DuplicateEmailException.class, 
						UsernameAlreadyExistsException.class,
						CraneNotAvailableException.class,
						PaymentAlreadyExistException.class,
						DuplicateCraneTypeException.class ,
						DuplicatePhoneException.class,
						PasswordChangeException.class})
	@ResponseStatus(HttpStatus.CONFLICT)
	public String handleConflict(RuntimeException e, Model model) {

		model.addAttribute("errormessage", e.getMessage());
		return "common/error";
	}

	@ExceptionHandler(CraneException.class)
	public String handleCraneException(CraneException ex, Model model) {

		model.addAttribute("errormessage", ex.getMessage());

		return "common/error";
	}
	
	@ExceptionHandler(RentalException.class)
	public String handleRentalException(RentalException ex, Model model) {

		model.addAttribute("errormessage", ex.getMessage());

		return "common/error";
	}
	
	@ExceptionHandler(PaymentException.class)
	public String handlePaymentException(PaymentException ex, Model model) {

		model.addAttribute("errormessage", ex.getMessage());

		return "common/error";
	}
	
	@ExceptionHandler(CustomerException.class)
	public String handleCustomerException(CustomerException ex, Model model) {

		model.addAttribute("errormessage", ex.getMessage());

		return "common/error";
	}
	
	@ExceptionHandler(PasswordChangeException.class)
	public String handlePasswordChangeException(PasswordChangeException ex, Model model) {

		model.addAttribute("errormessage", ex.getMessage());

		return "common/error";
	}
	
}
