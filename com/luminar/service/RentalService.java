/**
 * @author: Zeba T A
 * @purpose: Service Interface For Rental
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.util.List;

import com.luminar.dto.CustomerRentalFormDTO;
import com.luminar.dto.RentalFormDTO;
import com.luminar.entity.Rental;

public interface RentalService {

	public List<Rental> getAllRentals();

	public Long getTotalRentals();

	public List<Rental> getRecentRentals();

	public void saveRentalDetails(RentalFormDTO formDTO);

	public long countRentals();

	public long countByStatus(String status);

	public Rental getRentalById(Long rentalId);

	public void updateRental(Long rentalId, RentalFormDTO formDTO);

	public Rental getRentalForEdit(Long id);

	public void deleteRental(Long rentalId);

	public void updateRentalStatuses();

	public Long countByStatusByCutomerId(String status, Long customerId);

	public List<Rental> getRecentRentalsByCustomerId(Long customerId);

	public void saveCustomerRental(Long customerId, CustomerRentalFormDTO formDTO);

	public List<Rental> getRentalsByCustomerId(Long customerId);

	public void updateCustomerRental(Long rentalId, Long customerId, CustomerRentalFormDTO formDTO);
	
	public void cancelCustomerRental(Long rentalId, Long customerId);

}
