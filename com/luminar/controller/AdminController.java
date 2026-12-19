/**
 * @author Zeba T A
 * @purpose AdminController handles requests related to the admin dashboard and provides necessary data for rendering the dashboard view.
 * @since 2026
 */

package com.luminar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.luminar.service.CraneService;
import com.luminar.service.CustomerService;
import com.luminar.service.PaymentService;
import com.luminar.service.RentalService;

@Controller
@RequestMapping("/admin")
public class AdminController {
	
	private final PaymentService paymentService;
	private final CustomerService customerService;
	private final RentalService rentalService;
	private final CraneService craneService;
	
	// Constructor injection for the required services
	
	public AdminController(PaymentService paymentService, CustomerService customerService, RentalService rentalService,
			CraneService craneService) {
		this.paymentService = paymentService;
		this.customerService = customerService;
		this.rentalService = rentalService;
		this.craneService = craneService;
	}
//=====================================================================================================================================================

	@GetMapping("/dashboard")
	public String adminDashboard(Model model) {
		model.addAttribute("recentRentals",rentalService.getRecentRentals());
		model.addAttribute("totalCranes", craneService.getTotalCranes());
		model.addAttribute("totalCustomers", customerService.getTotalCustomers());
		model.addAttribute("totalRentals", rentalService.getTotalRentals());
		model.addAttribute("totalPayments", paymentService.getTotalPayments());
		return "admin/dashboard";
	}
	
//=====================================================================================================================================================
}
