/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for Payment 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.luminar.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long>{

	@Query("SELECT SUM(p.totalAmount) FROM Payment p")
	double findTotalPayment();
	
	Payment findByRental_RentalId(Long rentalId);
	
	
	@Query("""
		    SELECT p
		    FROM Payment p
		    JOIN FETCH p.rental r
		    JOIN FETCH r.customer
		    WHERE (:fromDate IS NULL OR p.paymentDate >= :fromDate)
		    AND (:toDate IS NULL OR p.paymentDate <= :toDate)
		    AND (:paymentMode IS NULL OR p.paymentMode = :paymentMode)
		    ORDER BY p.paymentDate DESC
		""")
		List<Payment> findPaymentReport(
		        @Param("fromDate") LocalDate fromDate,
		        @Param("toDate") LocalDate toDate,
		        @Param("paymentMode") String paymentMode);
	
	
	@Query("""
		    SELECT p
		    FROM Payment p
		    JOIN FETCH p.rental r
		    JOIN FETCH r.customer c
		    WHERE c.customerId = :customerId
		    ORDER BY p.paymentDate DESC, p.paymentId DESC
		""")
		List<Payment> findCustomerPaymentHistory(
		        @Param("customerId") Long customerId);
	
	
}
