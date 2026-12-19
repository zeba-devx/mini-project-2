/**
 * @author Zeba T A
 * @purpose ReportController class is used to handle the report related operations by admin.
 * @Since 2026
 */
package com.luminar.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.luminar.dto.CraneReportDto;
import com.luminar.entity.Payment;
import com.luminar.entity.Rental;
import com.luminar.service.ReportService;

@Controller
@RequestMapping("/admin")
public class ReportController {

	private final ReportService reportService;

	// Constructor injection for ReportService
	
	public ReportController(ReportService reportService) {
		this.reportService = reportService;
	}

//=======================================Reports==========================================================================================================
	
	@GetMapping("/reports")
	public String reportPage() {
		return "reports/report-page";
	}

//=======================================Rental Report==========================================================================================================
	
	@GetMapping("/rental-report")
	public String rentalReport(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,

			@RequestParam(required = false) String status,

			Model model) {

		if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {

			model.addAttribute("errorMessage", "From date cannot be after To date.");

			model.addAttribute("rentals", List.of());
			model.addAttribute("totalRentals", 0);
			model.addAttribute("totalRentalValue", BigDecimal.ZERO);

		} else {

			List<Rental> rentals = reportService.getRentalReport(fromDate, toDate, status);

			BigDecimal totalValue = rentals.stream().map(Rental::getTotalAmount).filter(Objects::nonNull)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			model.addAttribute("rentals", rentals);
			model.addAttribute("totalRentals", rentals.size());
			model.addAttribute("totalRentalValue", totalValue);
		}

		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);
		model.addAttribute("selectedStatus", status);

		return "reports/rental-report";
	}

//=======================================Payment Report==========================================================================================================

	@GetMapping("/payment-report")
	public String paymentReport(

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,

			@RequestParam(required = false) String paymentMode,

			Model model) {

		if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {

			model.addAttribute("errorMessage", "From date cannot be after To date.");

			model.addAttribute("payments", List.of());
			model.addAttribute("totalPayments", 0);
			model.addAttribute("totalCollection", BigDecimal.ZERO);

		} else {

			List<Payment> payments = reportService.getPaymentReport(fromDate, toDate, paymentMode);

			BigDecimal totalCollection = payments.stream().map(Payment::getTotalAmount).filter(Objects::nonNull)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			model.addAttribute("payments", payments);
			model.addAttribute("totalPayments", payments.size());
			model.addAttribute("totalCollection", totalCollection);
		}

		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);
		model.addAttribute("selectedPaymentMode", paymentMode);

		return "reports/payment-report";
	}
	
//=======================================Crane Report==========================================================================================================
	
	@GetMapping("/crane-report")
	public String craneReport(

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,

			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,

			Model model) {

		if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {

			model.addAttribute("errorMessage", "From date cannot be after To date.");

			model.addAttribute("cranes", List.of());
			model.addAttribute("totalCranes", 0);
			model.addAttribute("totalCraneBookings", 0);
			model.addAttribute("totalRentalDays", 0);
			model.addAttribute("totalRentalValue", BigDecimal.ZERO);

		} else {

			List<CraneReportDto> cranes = reportService.getCraneReport(fromDate, toDate);

			long totalBookings = cranes.stream().mapToLong(CraneReportDto::getTotalBookings).sum();

			long totalRentalDays = cranes.stream().mapToLong(CraneReportDto::getTotalRentalDays).sum();

			BigDecimal totalRentalValue = cranes.stream().map(CraneReportDto::getTotalRentalValue)
					.reduce(BigDecimal.ZERO, BigDecimal::add);

			model.addAttribute("cranes", cranes);
			model.addAttribute("totalCranes", cranes.size());
			model.addAttribute("totalCraneBookings", totalBookings);
			model.addAttribute("totalRentalDays", totalRentalDays);
			model.addAttribute("totalRentalValue", totalRentalValue);
		}

		model.addAttribute("fromDate", fromDate);
		model.addAttribute("toDate", toDate);

		return "reports/crane-report";
	}
}
