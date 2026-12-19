/**
 * @author: Zeba T A
 * @purpose: Service Interface For Payment
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;

import com.luminar.entity.Payment;

public interface PaymentService  {

	public long getTotalPayments();
	
	public List<Payment> getAllPayments();
	
	public void savePayment(Payment payment);
	
	public List<Payment> getCustomerPaymentHistory(Long customerId);
}
