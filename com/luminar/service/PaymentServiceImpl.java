/**
 * @author: Zeba T A
 * @purpose: Service implementation class for Payment
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luminar.entity.Payment;
import com.luminar.entity.Rental;
import com.luminar.exception.PaymentAlreadyExistException;
import com.luminar.exception.PaymentException;
import com.luminar.exception.RentalNotFoundException;
import com.luminar.repository.PaymentRepository;
import com.luminar.repository.RentalRepository;

@Service
public class PaymentServiceImpl implements PaymentService{
	
	private final PaymentRepository paymentRepository;
	private final RentalRepository rentalRepository;

	// Constructor injection for the required repository
	
	public PaymentServiceImpl(PaymentRepository paymentRepository,RentalRepository rentalRepository) {
		this.paymentRepository = paymentRepository;
			this.rentalRepository = rentalRepository;
	}

	//=================================================================================================================================
	
	/**
	 * Retrieves the total number of payment records stored in the system.
	 *
	 * @return total number of payments
	 */
	
	@Override
	public long getTotalPayments() {
		return paymentRepository.count();
	}

	//=================================================================================================================================

	/**
	 * Retrieves all payment records from the database.
	 *
	 * @return list of all payments
	 */
	@Override
	public List<Payment> getAllPayments() {
		return paymentRepository.findAll();
	}

	//=================================================================================================================================

	/**
	 * Saves a payment for an existing rental.
	 * Validates the rental details, checks whether a payment already exists,
	 * and ensures that payment is allowed only for pending rentals.
	 * Sets the payment date and total amount based on the associated rental.
	 * Updates the rental status to Confirmed after saving the payment.
	 * All operations are performed within a single transaction.
	 *
	 * @param payment the payment details to be saved
	 * @throws RentalNotFoundException if the rental details are invalid
	 *                                  or the specified rental does not exist
	 * @throws PaymentAlreadyExistException if a payment already exists for the rental
	 * @throws PaymentException if payment is attempted for a rental
	 *                          that is not in Pending status
	 */
	
	@Override
	@Transactional
	public void savePayment(Payment payment) {
		
		 if (payment.getRental() == null ||
			        payment.getRental().getRentalId() == null) {
			        throw new RentalNotFoundException("Invalid rental details");
			    }
		 
		Long rentalId = payment.getRental().getRentalId();
		
		Payment existingPayment = paymentRepository.findByRental_RentalId(rentalId);
		
		if(existingPayment != null) {
			throw new PaymentAlreadyExistException("Payment already exists for this rental.");
		}
		
		Rental rental = rentalRepository.findById(rentalId)
				.orElseThrow(() -> new RentalNotFoundException("Rental not found with id: " + rentalId));
		
		if (!"Pending".equalsIgnoreCase(rental.getRentalStatus())) {
	        throw new PaymentException(
	            "Payment is allowed only for pending rentals.");
	    }
		
		
		
		payment.setRental(rental);
		payment.setPaymentDate(LocalDate.now());
		payment.setTotalAmount(rental.getTotalAmount());
		rental.setPayment(payment);
		paymentRepository.save(payment);
		
		rental.setRentalStatus("Confirmed");
		
	}
	
	//=================================================================================================================================

	/**
	 * Retrieves the payment history of a specific customer.
	 * Uses a read-only transaction to fetch payments associated
	 * with the customer's rentals.
	 *
	 * @param customerId the ID of the customer
	 * @return list of payments made for the customer's rentals
	 */
	
	@Override
	@Transactional(readOnly = true)
	public List<Payment> getCustomerPaymentHistory(Long customerId) {

	    return paymentRepository.findCustomerPaymentHistory(customerId);
	}

}
