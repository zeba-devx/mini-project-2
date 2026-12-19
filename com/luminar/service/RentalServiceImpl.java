/**
 * @author: Zeba T A
 * @purpose: Service implementation class for Rental
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luminar.dto.CustomerRentalFormDTO;
import com.luminar.dto.RentalFormDTO;
import com.luminar.entity.Crane;
import com.luminar.entity.Customer;
import com.luminar.entity.Rental;
import com.luminar.entity.RentalItem;
import com.luminar.exception.RentalException;
import com.luminar.repository.CraneRepository;
import com.luminar.repository.CustomerRepository;
import com.luminar.repository.RentalItemRepository;
import com.luminar.repository.RentalRepository;

@Service
public class RentalServiceImpl implements RentalService {

	public final RentalRepository rentalRepository;
	private final CustomerRepository customerRepository;
	private final CraneRepository craneRepository;
	private final RentalItemRepository rentalItemRepository;

	// Constructor injection for the required repository

	public RentalServiceImpl(RentalRepository rentalRepository, CustomerRepository customerRepository,
			CraneRepository craneRepository, RentalItemRepository rentalItemRepository) {
		this.rentalRepository = rentalRepository;
		this.customerRepository = customerRepository;
		this.craneRepository = craneRepository;
		this.rentalItemRepository = rentalItemRepository;
	}

	//==========================================================================================================================================
	/**
	 * Retrieves all rentals from the database in descending order of rental ID,
	 * displaying the most recently created rentals first.
	 *
	 * @return list of all rentals
	 */

	@Override
	public List<Rental> getAllRentals() {
		return rentalRepository.findAll(Sort.by(Sort.Direction.DESC, "rentalId"));
	}

	//==========================================================================================================================================

	
	/**
	 * Retrieves the total number of rental records in the system.
	 *
	 * @return total number of rentals
	 */

	@Override
	public Long getTotalRentals() {
		return rentalRepository.count();
	}

	//==========================================================================================================================================

	/**
	 * Retrieves the five most recently created rental records.
	 *
	 * @return list of the five latest rentals
	 */

	@Override
	public List<Rental> getRecentRentals() {
		return rentalRepository.findTop5ByOrderByRentalIdDesc();
	}

	//==========================================================================================================================================

	/**
	 * Creates a new rental with one or more selected cranes. Validates the customer
	 * account, rental dates, crane selection, crane maintenance status, and booking
	 * availability. Calculates the rental duration and individual crane rental
	 * amounts, then calculates the grand total for the entire rental. Saves the
	 * rental along with its associated rental items within a single transaction.
	 *
	 * @param formDTO the form containing customer ID, rental dates, and selected
	 *                crane IDs
	 * @throws RentalException if the customer is invalid or inactive, rental dates
	 *                         are invalid, no cranes are selected, duplicate or
	 *                         invalid crane IDs are provided, a crane is under
	 *                         maintenance or already booked, or the rental rate is
	 *                         invalid
	 */

	@Override
	@Transactional
	public void saveRentalDetails(RentalFormDTO formDTO) {
		Customer customer = customerRepository.findById(formDTO.getCustomerId())
				.orElseThrow(() -> new RentalException("Customer not exists"));

		if (customer.getUser() == null || !customer.getUser().getEnable()) {
			throw new RentalException("Customer account is inactive");
		}

		LocalDate startDate = formDTO.getStartDate();
		LocalDate endDate = formDTO.getEndDate();

		if (startDate.isBefore(LocalDate.now())) {
			throw new RentalException("Start date cannot be in the past");
		}

		if (endDate.isBefore(startDate)) {
			throw new RentalException("End Date cannot be before Start Date");
		}

		List<Long> craneIds = formDTO.getCraneIds();
		if (craneIds == null || craneIds.isEmpty()) {
			throw new RentalException("Please select at least one crane");
		}

		if (new HashSet<>(craneIds).size() != craneIds.size()) {
			throw new RentalException("Same crane cannot be selected twice");
		}

		List<Crane> cranes = craneRepository.findAllById(craneIds);

		if (cranes.size() != craneIds.size()) {
			throw new RentalException("One or more selected cranes do not exist");
		}

		if (startDate == null || endDate == null) {
			throw new RentalException("Rental dates are required");
		}

		Rental rental = new Rental();

		rental.setCustomer(customer);
		rental.setStartDate(startDate);
		rental.setEndDate(endDate);
		rental.setRentalStatus("Pending");

		List<RentalItem> rentalItems = new ArrayList<>();

		BigDecimal grandTotal = BigDecimal.ZERO;

		// Inclusive rental days: both start and end dates count
		long rentalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

		// 6. Create RentalItems
		for (Crane crane : cranes) {

			if ("Maintenance".equalsIgnoreCase(crane.getCraneStatus())) {
				throw new RentalException("Crane " + crane.getCraneName() + " is under maintenance");
			}
			boolean alreadyBooked = rentalItemRepository.existsOverlappingBooking(crane.getCraneId(), startDate,
					endDate, List.of("Pending", "Confirmed", "Ongoing"));

			if (alreadyBooked) {
				throw new RentalException(
						"Crane " + crane.getCraneName() + " is already booked for the selected dates");
			}

			if (crane.getRatePerDay() == null || crane.getRatePerDay() <= 0) {
				throw new RentalException("Invalid rental rate for crane " + crane.getCraneName());
			}

			BigDecimal rate = BigDecimal.valueOf(crane.getRatePerDay());
			BigDecimal itemAmount = rate.multiply(BigDecimal.valueOf(rentalDays));

			RentalItem item = new RentalItem();
			item.setRental(rental);
			item.setCrane(crane);
			item.setRatePerDay(rate);
			item.setTotalAmount(itemAmount);

			rentalItems.add(item);
			grandTotal = grandTotal.add(itemAmount);
		}

		// 7. Set rental items and grand total
		rental.setRentalItems(rentalItems);
		rental.setTotalAmount(grandTotal);

		// 8. Save rental and its items
		rentalRepository.save(rental);

	}

	//==========================================================================================================================================

	/**
	 * Retrieves the total number of rental records.
	 *
	 * @return total rental count
	 */

	@Override
	public long countRentals() {
		return rentalRepository.count();
	}

	//==========================================================================================================================================

	/**
	 * Counts the number of rentals belonging to a particular status.
	 *
	 * @param status the rental status to be counted
	 * @return number of rentals with the specified status
	 */

	@Override
	public long countByStatus(String status) {
		return rentalRepository.countByRentalStatus(status);
	}

	//==========================================================================================================================================

	/**
	 * Retrieves a rental along with its associated details using its ID. Uses a
	 * read-only transaction to fetch the rental information.
	 *
	 * @param rentalId the ID of the rental
	 * @return the rental with its associated details
	 * @throws RentalException if no rental exists with the specified ID
	 */

	@Override
	@Transactional(readOnly = true)
	public Rental getRentalById(Long rentalId) {

		return rentalRepository.findRentalWithDetails(rentalId)
				.orElseThrow(() -> new RentalException("Rental not found with ID: " + rentalId));
	}
	
	//==========================================================================================================================================

	/**
	 * Updates an existing rental and its associated crane selections. Prevents
	 * modification of paid rentals and rentals that are not in Pending or Confirmed
	 * status. Validates the customer, rental dates, selected cranes, maintenance
	 * status, booking availability, and rental rates. Recalculates individual
	 * rental item amounts and the grand total before saving the updated rental.
	 *
	 * @param rentalId the ID of the rental to be updated
	 * @param formDTO  the form containing updated customer ID, rental dates, and
	 *                 selected crane IDs
	 * @throws RentalException if the rental does not exist, is already paid, cannot
	 *                         be edited, the customer is invalid or inactive,
	 *                         rental dates or crane selections are invalid, a crane
	 *                         is under maintenance or already booked, or the rental
	 *                         rate is invalid
	 */

	@Override
	@Transactional
	public void updateRental(Long rentalId, RentalFormDTO formDTO) {

		// 1. Fetch existing rental
		Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RentalException("Rental not found"));

		// 2. Check payment
		if (rental.getPayment() != null) {
			throw new RentalException("Paid rentals cannot be edited");
		}

		// 3. Check rental status
		if (!List.of("Pending", "Confirmed").contains(rental.getRentalStatus())) {
			throw new RentalException("This rental cannot be edited");
		}

		// 4. Validate customer
		Customer customer = customerRepository.findById(formDTO.getCustomerId())
				.orElseThrow(() -> new RentalException("Customer not found"));

		if (customer.getUser() == null || !customer.getUser().getEnable()) {
			throw new RentalException("Customer account is inactive");
		}

		// 5. Validate dates
		LocalDate startDate = formDTO.getStartDate();
		LocalDate endDate = formDTO.getEndDate();

		if (startDate == null || endDate == null) {
			throw new RentalException("Rental dates are required");
		}

		if (startDate.isBefore(LocalDate.now())) {
			throw new RentalException("Start date cannot be in the past");
		}

		if (endDate.isBefore(startDate)) {
			throw new RentalException("End date cannot be before start date");
		}

		// 6. Validate crane selection
		List<Long> craneIds = formDTO.getCraneIds();

		if (craneIds == null || craneIds.isEmpty()) {
			throw new RentalException("Please select at least one crane");
		}

		if (new HashSet<>(craneIds).size() != craneIds.size()) {
			throw new RentalException("Same crane cannot be selected twice");
		}

		// 7. Fetch selected cranes
		List<Crane> cranes = craneRepository.findAllById(craneIds);

		if (cranes.size() != craneIds.size()) {
			throw new RentalException("One or more selected cranes do not exist");
		}

		long rentalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;

		BigDecimal grandTotal = BigDecimal.ZERO;

		List<RentalItem> updatedItems = new ArrayList<>();

		// 8. Validate cranes and calculate amounts
		for (Crane crane : cranes) {

			if ("Maintenance".equalsIgnoreCase(crane.getCraneStatus())) {
				throw new RentalException(crane.getCraneName() + " is under maintenance");
			}

			boolean alreadyBooked = rentalItemRepository.existsOverlappingBooking(crane.getCraneId(), rentalId,
					startDate, endDate, List.of("Pending", "Confirmed", "Ongoing"));

			if (alreadyBooked) {
				throw new RentalException(crane.getCraneName() + " is already booked for these dates");
			}

			if (crane.getRatePerDay() == null || crane.getRatePerDay() <= 0) {
				throw new RentalException("Invalid rate for " + crane.getCraneName());
			}

			BigDecimal rate = BigDecimal.valueOf(crane.getRatePerDay());

			BigDecimal itemAmount = rate.multiply(BigDecimal.valueOf(rentalDays));

			RentalItem item = new RentalItem();
			item.setRental(rental);
			item.setCrane(crane);
			item.setRatePerDay(rate);
			item.setTotalAmount(itemAmount);

			updatedItems.add(item);

			grandTotal = grandTotal.add(itemAmount);
		}

		// 9. Update existing rental
		rental.setCustomer(customer);
		rental.setStartDate(startDate);
		rental.setEndDate(endDate);

		rental.getRentalItems().clear();
		rental.getRentalItems().addAll(updatedItems);
		rental.setTotalAmount(grandTotal);

		// 10. Save
		rentalRepository.save(rental);

	}

	//==========================================================================================================================================

	/**
	 * Retrieves a rental for editing after checking its payment and rental status.
	 * Only unpaid rentals with Pending or Confirmed status are allowed to be
	 * edited.
	 *
	 * @param id the ID of the rental
	 * @return the rental details to be edited
	 * @throws RentalException if the rental does not exist, is already paid, or
	 *                         cannot be edited
	 */

	@Override
	public Rental getRentalForEdit(Long id) {

		Rental rental = rentalRepository.findById(id).orElseThrow(() -> new RentalException("Rental not found"));

		// Check payment
		if (rental.getPayment() != null) {
			throw new RentalException("Paid rentals cannot be edited");
		}

		// Allow editing only Pending and Confirmed rentals
		if (!List.of("Pending", "Confirmed").contains(rental.getRentalStatus())) {

			throw new RentalException("Only Pending or Confirmed rentals can be edited");
		}

		return rental;
	}

	//==========================================================================================================================================

	/**
	 * Deletes an existing rental from the system. Prevents deletion if a payment
	 * has already been recorded for the rental.
	 *
	 * @param rentalId the ID of the rental to be deleted
	 * @throws RentalException if the rental does not exist or payment has already
	 *                         been completed
	 */

	@Override
	@Transactional
	public void deleteRental(Long rentalId) {
		Rental rental = rentalRepository.findById(rentalId)
				.orElseThrow(() -> new RentalException("Rental not found with ID: " + rentalId));

		// Prevent deletion if payment is completed
		if (rental.getPayment() != null) {
			throw new RentalException("Paid rentals cannot be deleted");
		}

		rentalRepository.delete(rental);

	}

	//==========================================================================================================================================

	/**
	 * Automatically updates rental statuses based on their start and end dates.
	 * Changes Confirmed rentals to Ongoing when their rental period begins, or
	 * directly to Completed if their rental period has ended. Changes Ongoing
	 * rentals to Completed when their end date passes. Uses the Asia/Kolkata time
	 * zone to determine the current date.
	 */

	@Override
	@Transactional
	public void updateRentalStatuses() {

		LocalDate today = LocalDate.now(ZoneId.of("Asia/Kolkata"));

		// 1. Confirmed rentals whose start date has arrived
		List<Rental> confirmedRentals = rentalRepository.findByRentalStatusAndStartDateLessThanEqual("Confirmed",
				today);

		for (Rental rental : confirmedRentals) {

			// If the entire rental period has already passed
			if (rental.getEndDate().isBefore(today)) {
				rental.setRentalStatus("Completed");
			} else {
				rental.setRentalStatus("Ongoing");
			}
		}

		// 2. Ongoing rentals whose end date has passed
		List<Rental> ongoingRentals = rentalRepository.findByRentalStatusAndEndDateBefore("Ongoing", today);

		for (Rental rental : ongoingRentals) {
			rental.setRentalStatus("Completed");
		}
	}

	//==========================================================================================================================================

	/**
	 * Counts the rentals belonging to a specific customer based on their rental
	 * status.
	 *
	 * @param status     the rental status to be counted
	 * @param customerId the ID of the customer
	 * @return number of rentals matching the specified status for the given
	 *         customer
	 */

	@Override
	public Long countByStatusByCutomerId(String status, Long customerId) {
		return rentalRepository.countByRentalStatusAndCustomer_CustomerId(status, customerId);
	}

	//==========================================================================================================================================

	/**
	 * Retrieves the five most recently created rentals belonging to a specific
	 * customer.
	 *
	 * @param customerId the ID of the customer
	 * @return list of the customer's five most recent rentals
	 */

	@Override
	public List<Rental> getRecentRentalsByCustomerId(Long customerId) {
		return rentalRepository.findTop5ByCustomer_CustomerIdOrderByRentalIdDesc(customerId);
	}

	//==========================================================================================================================================

	/**
	 * Creates a new rental request on behalf of a customer. Converts the customer
	 * rental form into the general rental form and reuses the existing rental
	 * creation logic.
	 *
	 * @param customerId the ID of the customer creating the rental
	 * @param formDTO    the form containing rental dates and selected crane IDs
	 */

	@Override
	@Transactional
	public void saveCustomerRental(Long customerId, CustomerRentalFormDTO formDTO) {

		RentalFormDTO rentalForm = new RentalFormDTO();

		rentalForm.setCustomerId(customerId);
		rentalForm.setStartDate(formDTO.getStartDate());
		rentalForm.setEndDate(formDTO.getEndDate());
		rentalForm.setCraneIds(formDTO.getCraneIds());

		saveRentalDetails(rentalForm);
	}

	//==========================================================================================================================================

	/**
	 * Retrieves all rentals belonging to a specific customer, including their
	 * associated rental details. Uses a read-only transaction.
	 *
	 * @param customerId the ID of the customer
	 * @return list of rentals associated with the specified customer
	 */

	@Override
	@Transactional(readOnly = true)
	public List<Rental> getRentalsByCustomerId(Long customerId) {

		return rentalRepository.findCustomerRentalsWithDetails(customerId);
	}

	//==========================================================================================================================================

	/**
	 * Updates an existing rental requested by a customer. Verifies rental ownership
	 * and prevents modification of paid rentals or rentals that are not in Pending
	 * status. Converts the customer rental form into the general rental form and
	 * reuses the existing rental update implementation.
	 *
	 * @param rentalId   the ID of the rental to be updated
	 * @param customerId the ID of the customer requesting the update
	 * @param formDTO    the form containing updated rental dates and selected crane
	 *                   IDs
	 * @throws RentalException if the rental does not exist, does not belong to the
	 *                         customer, is already paid, or is not in Pending
	 *                         status
	 */
	@Override
	@Transactional
	public void updateCustomerRental(Long rentalId, Long customerId, CustomerRentalFormDTO formDTO) {

		Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RentalException("Rental not found"));

		// Check ownership
		if (!rental.getCustomer().getCustomerId().equals(customerId)) {
			throw new RentalException("You are not authorized to update this rental");
		}

		// Paid rentals cannot be edited
		if (rental.getPayment() != null) {
			throw new RentalException("Paid rentals cannot be edited");
		}

		// Customer can edit only pending rentals
		if (!"Pending".equalsIgnoreCase(rental.getRentalStatus())) {
			throw new RentalException("Only pending rentals can be edited");
		}

		// Convert customer DTO into existing admin DTO
		RentalFormDTO rentalForm = new RentalFormDTO();

		rentalForm.setCustomerId(customerId);
		rentalForm.setStartDate(formDTO.getStartDate());
		rentalForm.setEndDate(formDTO.getEndDate());
		rentalForm.setCraneIds(formDTO.getCraneIds());

		// Reuse existing rental update implementation
		updateRental(rentalId, rentalForm);
	}

	//==========================================================================================================================================

	/**
	 * Cancels an existing rental requested by a customer.
	 * Verifies rental ownership and prevents cancellation of paid rentals
	 * or rentals that are not in Pending status.
	 * Updates the rental status to Cancelled instead of deleting
	 * the rental record from the database.
	 *
	 * @param rentalId the ID of the rental to be cancelled
	 * @param customerId the ID of the customer requesting cancellation
	 * @throws RentalException if the rental does not exist,
	 *                          does not belong to the customer,
	 *                          is already paid, or is not in Pending status
	 */
	
	@Override
	@Transactional
	public void cancelCustomerRental(Long rentalId, Long customerId) {

		Rental rental = rentalRepository.findById(rentalId).orElseThrow(() -> new RentalException("Rental not found"));

		// Verify ownership
		if (!rental.getCustomer().getCustomerId().equals(customerId)) {
			throw new RentalException("You are not authorized to cancel this rental");
		}

		// Prevent cancellation of paid rentals
		if (rental.getPayment() != null) {
			throw new RentalException("Paid rentals cannot be cancelled");
		}

		// Only Pending rentals can be cancelled
		if (!"Pending".equalsIgnoreCase(rental.getRentalStatus())) {
			throw new RentalException("Only pending rentals can be cancelled");
		}

		// Update status instead of deleting the record
		rental.setRentalStatus("Cancelled");
	}

}
