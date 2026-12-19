/**
 * @author Zeba T A
 * @purpose AdminPaymentController class is used to handle the payment related operations by admin.
 * @Since 2026
 */

package com.luminar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.luminar.entity.Payment;
import com.luminar.entity.Rental;
import com.luminar.service.PaymentService;
import com.luminar.service.RentalService;

@Controller
@RequestMapping("/admin")
public class AdminPaymentController {
	
	private final PaymentService paymentService;
	private final RentalService rentalService;

	// Constructor injection for the required services
	
	public AdminPaymentController(PaymentService paymentService, RentalService rentalService) {
		this.paymentService = paymentService;
		this.rentalService = rentalService;
	}

//=========================================Payments============================================================================================================
	@GetMapping("/payments")
	public String viewPayments(Model model) {
		model.addAttribute("payments", paymentService.getAllPayments());

	    model.addAttribute("rentals", rentalService.getAllRentals());

	    return "payments/payment-page";
	}

//===================================================Make Payment==================================================================================================

	@GetMapping("/make-payment/{id}")
	public String makePayment(@PathVariable Long id,Model model) {
		Rental rental = rentalService.getRentalById(id);
		
		Payment payment = new Payment();
		
		payment.setRental(rental);
		
		model.addAttribute("payment", payment);
		model.addAttribute("rental", rental);
		return "payments/make-payment";
	}

//=======================================Save Payment==========================================================================================================
	@PostMapping("/save-payment")
	public String savePayment(@ModelAttribute("payment") Payment payment) {
		paymentService.savePayment(payment);
		return "redirect:/admin/payments";
	}
}
