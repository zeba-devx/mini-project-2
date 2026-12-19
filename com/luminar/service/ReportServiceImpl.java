/**
 * @author: Zeba T A
 * @purpose: Service implementation class for Report
 * @version: 1.0
 * @since: 2026
 */
package com.luminar.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.luminar.dto.CraneReportDto;
import com.luminar.entity.Crane;
import com.luminar.entity.Payment;
import com.luminar.entity.Rental;
import com.luminar.entity.RentalItem;
import com.luminar.repository.CraneRepository;
import com.luminar.repository.PaymentRepository;
import com.luminar.repository.RentalItemRepository;
import com.luminar.repository.RentalRepository;

@Service
public class ReportServiceImpl implements ReportService {

	private final RentalRepository rentalRepository;
	private final PaymentRepository paymentRepository;
	private final CraneRepository craneRepository;
	private final RentalItemRepository rentalItemRepository;
	
	// Constructor injection for the required repository

	public ReportServiceImpl(RentalRepository rentalRepository, PaymentRepository paymentRepository,
			CraneRepository craneRepository, RentalItemRepository rentalItemRepository) {

		this.rentalRepository = rentalRepository;
		this.paymentRepository = paymentRepository;
		this.craneRepository = craneRepository;
		this.rentalItemRepository = rentalItemRepository;
	}

	//============================================================================================================================================
	
	/**
	 * Generates a rental report based on the selected date range
	 * and rental status.
	 * Converts blank status values to null so that the report
	 * can be generated without a status filter.
	 * Uses a read-only transaction to retrieve rental records.
	 *
	 * @param fromDate the starting date of the report period
	 * @param toDate the ending date of the report period
	 * @param status the rental status used to filter the report;
	 *               null or blank to include all statuses
	 * @return list of rentals matching the specified filters
	 */
	
	@Override
	@Transactional(readOnly = true)
	public List<Rental> getRentalReport(LocalDate fromDate, LocalDate toDate, String status) {

		if (status != null && status.isBlank()) {
			status = null;
		}

		return rentalRepository.findRentalReport(fromDate, toDate, status);
	}

	//============================================================================================================================================

	/**
	 * Generates a payment report based on the selected date range
	 * and payment mode.
	 * Converts blank payment mode values to null so that the report
	 * can be generated without a payment mode filter.
	 * Uses a read-only transaction to retrieve payment records.
	 *
	 * @param fromDate the starting date of the report period
	 * @param toDate the ending date of the report period
	 * @param paymentMode the payment mode used to filter the report;
	 *                    null or blank to include all payment modes
	 * @return list of payments matching the specified filters
	 */
	
	@Override
	@Transactional(readOnly = true)
	public List<Payment> getPaymentReport(LocalDate fromDate, LocalDate toDate, String paymentMode) {

		if (paymentMode != null && paymentMode.isBlank()) {
			paymentMode = null;
		}

		return paymentRepository.findPaymentReport(fromDate, toDate, paymentMode);
	}

	//============================================================================================================================================

	/**
	 * Generates a crane-wise rental report for the specified date range.
	 * Retrieves all cranes, including those without any bookings,
	 * and creates a report DTO for each crane.
	 * Processes rental items belonging to Confirmed, Ongoing, and
	 * Completed rentals, excluding Pending and Cancelled rentals.
	 * Calculates the rental days and rental value falling within
	 * the selected report period using the rental rate saved
	 * at the time of booking.
	 * Returns the report containing individual crane rental details.
	 *
	 * @param fromDate the starting date of the report period;
	 *                 null to include bookings without a start-date restriction
	 * @param toDate the ending date of the report period;
	 *               null to include bookings without an end-date restriction
	 * @return list of crane report DTOs, including cranes with no bookings
	 */
	
	@Override
	@Transactional(readOnly = true)
	public List<CraneReportDto> getCraneReport(LocalDate fromDate, LocalDate toDate) {

		// Get all cranes, including cranes with no bookings
		List<Crane> cranes = craneRepository.findAllForCraneReport();

		// Create one report DTO for each crane
		Map<Long, CraneReportDto> reportMap = new LinkedHashMap<>();

		for (Crane crane : cranes) {
			reportMap.put(crane.getCraneId(), new CraneReportDto(crane));
		}

		// Get all rental items with crane and rental details
		List<RentalItem> rentalItems = rentalItemRepository.findAllForCraneReport();

		// Only paid, non-cancelled rental bookings count
		Set<String> includedStatuses = Set.of("CONFIRMED", "ONGOING", "COMPLETED");

		for (RentalItem item : rentalItems) {

			Rental rental = item.getRental();

			if (rental == null || rental.getRentalStatus() == null) {
				continue;
			}

			if (!includedStatuses.contains(rental.getRentalStatus().toUpperCase(Locale.ROOT))) {
				continue;
			}

			LocalDate rentalStart = rental.getStartDate();
			LocalDate rentalEnd = rental.getEndDate();

			// Find the portion of the booking within the report period
			LocalDate reportStart = rentalStart;
			LocalDate reportEnd = rentalEnd;

			if (fromDate != null && fromDate.isAfter(reportStart)) {
				reportStart = fromDate;
			}

			if (toDate != null && toDate.isBefore(reportEnd)) {
				reportEnd = toDate;
			}

			// No overlap with the selected date range
			if (reportStart.isAfter(reportEnd)) {
				continue;
			}

			// Inclusive rental days
			long rentalDays = ChronoUnit.DAYS.between(reportStart, reportEnd) + 1;

			// Use the rate saved at booking time, not the crane's current rate
			BigDecimal rate = item.getRatePerDay() != null ? item.getRatePerDay() : BigDecimal.ZERO;

			BigDecimal rentalValue = rate.multiply(BigDecimal.valueOf(rentalDays));

			Long craneId = item.getCrane().getCraneId();

			CraneReportDto report = reportMap.get(craneId);

			if (report != null) {
				report.addRental(rental.getRentalId(), rentalDays, rentalValue);
			}
		}

		return new ArrayList<>(reportMap.values());
	}
}
