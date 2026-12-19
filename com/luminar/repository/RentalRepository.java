/**
 * @author : Zeba T A
 * @purpose This is a Repository Interface for Rental 
 * @version 1.0
 * @since 2026 
 */
package com.luminar.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.luminar.entity.Rental;

public interface RentalRepository extends JpaRepository<Rental, Long>{

	List<Rental> findTop5ByOrderByRentalIdDesc();
	
	long countByRentalStatus(String rentalStatus);
	
	@Query("""
		    SELECT DISTINCT r
		    FROM Rental r
		    LEFT JOIN FETCH r.customer
		    LEFT JOIN FETCH r.rentalItems ri
		    LEFT JOIN FETCH ri.crane c
		    LEFT JOIN FETCH c.craneType
		    LEFT JOIN FETCH r.payment
		    WHERE r.rentalId = :rentalId
		""")
		Optional<Rental> findRentalWithDetails(@Param("rentalId") Long rentalId);
	
	List<Rental> findByRentalStatusAndStartDateLessThanEqual(
	        String rentalStatus, LocalDate date);

	List<Rental> findByRentalStatusAndEndDateBefore(
	        String rentalStatus, LocalDate date);
	
	
	@Query("""
		    SELECT DISTINCT r
		    FROM Rental r
		    LEFT JOIN FETCH r.customer
		    LEFT JOIN FETCH r.rentalItems ri
		    LEFT JOIN FETCH ri.crane c
		    LEFT JOIN FETCH c.craneType
		    LEFT JOIN FETCH r.payment
		    WHERE (:fromDate IS NULL OR r.startDate >= :fromDate)
		    AND (:toDate IS NULL OR r.startDate <= :toDate)
		    AND (:status IS NULL OR r.rentalStatus = :status)
		    ORDER BY r.rentalId DESC
		""")
		List<Rental> findRentalReport(
		        @Param("fromDate") LocalDate fromDate,
		        @Param("toDate") LocalDate toDate,
		        @Param("status") String status);
	
	Long countByRentalStatusAndCustomer_CustomerId(String rentalStatus, Long customerId);
	
	List<Rental> findTop5ByCustomer_CustomerIdOrderByRentalIdDesc(Long customerId);
	
	@Query("""
		    SELECT DISTINCT r
		    FROM Rental r
		    LEFT JOIN FETCH r.customer
		    LEFT JOIN FETCH r.rentalItems ri
		    LEFT JOIN FETCH ri.crane c
		    LEFT JOIN FETCH c.craneType
		    LEFT JOIN FETCH r.payment
		    WHERE r.customer.customerId = :customerId
		    ORDER BY r.rentalId DESC
		""")
		List<Rental> findCustomerRentalsWithDetails(
		        @Param("customerId") Long customerId);
		
}
