/**
 * @author Zeba T A
 * @purpose CustomerController class is used to handle the customer related operations by customer.
 * @Since 2026
 */
package com.luminar.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.luminar.dto.ChangePasswordDTO;
import com.luminar.dto.CraneOptionDTO;
import com.luminar.dto.CustomerProfileDTO;
import com.luminar.dto.CustomerRentalFormDTO;
import com.luminar.entity.Crane;
import com.luminar.entity.Customer;
import com.luminar.entity.Payment;
import com.luminar.entity.Rental;
import com.luminar.exception.CustomerException;
import com.luminar.exception.PasswordChangeException;
import com.luminar.exception.RentalException;
import com.luminar.security.CustomerUserDetails;
import com.luminar.service.CraneService;
import com.luminar.service.CraneTypeService;
import com.luminar.service.CustomerService;
import com.luminar.service.PaymentService;
import com.luminar.service.RentalService;
import com.luminar.service.UserService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/customer")
public class CustomerController {

	private final CustomerService customerService;
	private final RentalService rentalService;
	private final CraneService craneService;
	private final CraneTypeService craneTypeService;
	private final UserService userService;
	private final PaymentService paymentService;

	// Constructor injection for the required services
	
	public CustomerController(CustomerService customerService, RentalService rentalService, CraneService craneService,
			CraneTypeService craneTypeService, UserService userService, PaymentService paymentService) {
		this.customerService = customerService;
		this.rentalService = rentalService;
		this.craneService = craneService;
		this.craneTypeService = craneTypeService;
		this.userService = userService;
		this.paymentService = paymentService;

	}

//========================================Dashboard=======================================================================================================
	@GetMapping("/dashboard")
	public String customerDashboard(@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {
		Long userid = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userid);

		model.addAttribute("customer", customer);
		model.addAttribute("totalRentals", customer.getRentals().size());

		model.addAttribute("pendingRentals",
				rentalService.countByStatusByCutomerId("Pending", customer.getCustomerId()));

		model.addAttribute("ongoingRentals",
				rentalService.countByStatusByCutomerId("Ongoing", customer.getCustomerId()));

		model.addAttribute("completedRentals",
				rentalService.countByStatusByCutomerId("Completed", customer.getCustomerId()));

		model.addAttribute("confirmedRentals",
				rentalService.countByStatusByCutomerId("Confirmed", customer.getCustomerId()));

		model.addAttribute("recentRentals", rentalService.getRecentRentalsByCustomerId(customer.getCustomerId()));

		return "customer/dashboard";
	}

//=======================================Browse Cranes==========================================================================================================
	@GetMapping("/browse-cranes")
	public String browseCranes(@RequestParam(required = false) Long typeId,
			@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {

		List<Crane> cranes;
		Long userid = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userid);

		model.addAttribute("customer", customer);

		if (typeId == null) {
			cranes = craneService.getAllCranes();
		} else {
			cranes = craneService.getCraneOfTypeId(typeId);
		}

		model.addAttribute("cranes", cranes);
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("selectedTypeId", typeId);

		return "customer/browse-cranes";
	}

//=======================================Crane Details==========================================================================================================
	@GetMapping("/crane-details/{id}")
	public String craneDetails(@PathVariable Long id, @AuthenticationPrincipal CustomerUserDetails userDetails,
			Model model) {
		Long userid = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userid);

		model.addAttribute("customer", customer);
		model.addAttribute("crane", craneService.getCraneById(id));

		return "customer/crane-details";
	}
	
//=======================================Add Rentals==========================================================================================================	

	@GetMapping("/add-rental")
	public String addRental(@RequestParam(required = false) Long craneId,
			@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		CustomerRentalFormDTO form = new CustomerRentalFormDTO();

		List<CraneOptionDTO> selectedCraneItems = new ArrayList<>();

		// Preselect crane when coming from Crane Details
		if (craneId != null) {

			Crane crane = craneService.getCraneById(craneId);

			form.getCraneIds().add(craneId);

			selectedCraneItems.add(new CraneOptionDTO(crane.getCraneId(), crane.getCraneName(),
					crane.getRegistrationNumber(), crane.getCapacity(), crane.getRatePerDay()));
		}

		model.addAttribute("customer", customer);
		model.addAttribute("rentalForm", form);
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("selectedCraneItems", selectedCraneItems);

		return "customer/add-rental";
	}

//=======================================Get Available Cranes==========================================================================================================
	@GetMapping("/available-cranes/{typeId}")
	@ResponseBody
	public List<CraneOptionDTO> getAvailableCranes(@PathVariable Long typeId) {

		return craneService.getAvailableCraneByType(typeId);
	}

//=======================================Save Rentals==========================================================================================================
	@PostMapping("/save-rental")
	public String saveRental(@Valid @ModelAttribute("rentalForm") CustomerRentalFormDTO formDTO, BindingResult result,
			@AuthenticationPrincipal CustomerUserDetails userDetails, Model model,
			RedirectAttributes redirectAttributes) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		// Validate form fields
		if (result.hasErrors()) {
			populateRentalFormModel(customer, formDTO, model);
			return "customer/add-rental";
		}

		try {

			rentalService.saveCustomerRental(customer.getCustomerId(), formDTO);

			redirectAttributes.addFlashAttribute("successMessage",
					"Your rental booking request was submitted successfully.");

			return "redirect:/customer/my-rentals";

		} catch (RentalException e) {

			populateRentalFormModel(customer, formDTO, model);

			model.addAttribute("rentalError", e.getMessage());

			return "customer/add-rental";
		}
	}

	private void populateRentalFormModel(Customer customer, CustomerRentalFormDTO formDTO, Model model) {

		model.addAttribute("customer", customer);
		model.addAttribute("rentalForm", formDTO);

		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());

		List<CraneOptionDTO> selectedCraneItems = (formDTO.getCraneIds() == null || formDTO.getCraneIds().isEmpty())
				? List.of()
				: craneService.getCraneOptionsByIds(formDTO.getCraneIds());

		model.addAttribute("selectedCraneItems", selectedCraneItems);
	}

//=======================================My Rentals==========================================================================================================
	@GetMapping("/my-rentals")
	public String myRentals(@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		List<Rental> rentals = rentalService.getRentalsByCustomerId(customer.getCustomerId());

		model.addAttribute("customer", customer);
		model.addAttribute("rentals", rentals);

		return "customer/my-rentals";
	}

//=======================================Edit Rentals==========================================================================================================
	
	@GetMapping("/edit-rental/{rentalId}")
	public String editRental(@PathVariable Long rentalId, @AuthenticationPrincipal CustomerUserDetails userDetails,
			Model model) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		Rental rental = rentalService.getRentalForEdit(rentalId);

		// Verify rental ownership
		if (!rental.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
			return "redirect:/customer/rentals";
		}

		CustomerRentalFormDTO formDTO = new CustomerRentalFormDTO();

		formDTO.setStartDate(rental.getStartDate());
		formDTO.setEndDate(rental.getEndDate());

		List<Long> craneIds = rental.getRentalItems().stream().map(item -> item.getCrane().getCraneId()).toList();

		formDTO.setCraneIds(craneIds);

		List<CraneOptionDTO> selectedCraneItems = craneService.getCraneOptionsByIds(craneIds);

		model.addAttribute("customer", customer);
		model.addAttribute("rentalForm", formDTO);
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("selectedCraneItems", selectedCraneItems);
		model.addAttribute("rentalId", rentalId);

		return "customer/edit-rental";
	}

//=======================================Update Rentals==========================================================================================================
	
	@PostMapping("/update-rental/{rentalId}")
	public String updateRental(@PathVariable Long rentalId,
			@Valid @ModelAttribute("rentalForm") CustomerRentalFormDTO formDTO, BindingResult result,
			@AuthenticationPrincipal CustomerUserDetails userDetails, Model model,
			RedirectAttributes redirectAttributes) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		// Validate form fields
		if (result.hasErrors()) {
			populateRentalFormModel(customer, formDTO, model);
			model.addAttribute("rentalId", rentalId);
			return "customer/edit-rental";
		}

		try {

			rentalService.updateCustomerRental(rentalId, customer.getCustomerId(), formDTO);

			redirectAttributes.addFlashAttribute("successMessage",
					"Your rental booking request was updated successfully.");

			return "redirect:/customer/rentals";

		} catch (RentalException e) {

			populateRentalFormModel(customer, formDTO, model);
			model.addAttribute("rentalError", e.getMessage());
			model.addAttribute("rentalId", rentalId);

			return "customer/edit-rental";
		}
	}

//=======================================Cancel Rentals==========================================================================================================
	
	@PostMapping("/cancel-rental/{rentalId}")
	public String cancelRental(@PathVariable Long rentalId, @AuthenticationPrincipal CustomerUserDetails userDetails,
			RedirectAttributes redirectAttributes) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		try {

			rentalService.cancelCustomerRental(rentalId, customer.getCustomerId());

			redirectAttributes.addFlashAttribute("successMessage",
					"Your rental booking request was canceled successfully.");

		} catch (RentalException e) {

			redirectAttributes.addFlashAttribute("rentalError", e.getMessage());
		}

		return "redirect:/customer/rentals";
	}

//=======================================View Rentals==========================================================================================================
	
	@GetMapping("/view-rental/{rentalId}")
	public String viewRentalDetails(@PathVariable Long rentalId,
			@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {
		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		Rental rental = rentalService.getRentalById(rentalId);

		// Verify rental ownership
		if (!rental.getCustomer().getCustomerId().equals(customer.getCustomerId())) {
			return "redirect:/customer/rentals";
		}

		model.addAttribute("customer", customer);
		model.addAttribute("rental", rental);

		return "customer/view-rental";
	}

//=======================================Profile Management==========================================================================================================
	
	@GetMapping("/profile")
	public String viewProfile(@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {
		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		model.addAttribute("customer", customer);

		return "customer/profile";
	}

//=======================================Edit Profile==========================================================================================================
	
	@GetMapping("/edit-profile")
	public String editProfile(@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		CustomerProfileDTO profileDTO = new CustomerProfileDTO();

		profileDTO.setCustomerName(customer.getCustomerName());
		profileDTO.setAddress(customer.getAddress());
		profileDTO.setPhone(customer.getPhone());
		profileDTO.setUserEmail(customer.getUser().getUserEmail());

		model.addAttribute("customer", customer);
		model.addAttribute("profileForm", profileDTO);

		return "customer/edit-profile";
	}

//=======================================Update Profile==========================================================================================================
	
	@PostMapping("/update-profile")
	public String updateProfile(@Valid @ModelAttribute("profileForm") CustomerProfileDTO profileDTO,
			BindingResult result, @AuthenticationPrincipal CustomerUserDetails userDetails, Model model,
			RedirectAttributes redirectAttributes) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		// Validate form fields
		if (result.hasErrors()) {

			model.addAttribute("customer", customer);

			return "customer/edit-profile";
		}

		try {

			customerService.updateCustomerProfile(customer.getCustomerId(), profileDTO);

			redirectAttributes.addFlashAttribute("successMessage", "Your profile was updated successfully.");

			return "redirect:/customer/profile";

		} catch (CustomerException e) {

			model.addAttribute("customer", customer);
			model.addAttribute("profileError", e.getMessage());

			return "customer/edit-profile";
		}
	}

//=======================================Change Password==========================================================================================================

	@GetMapping("/change-password")
	public String changePassword(@AuthenticationPrincipal CustomerUserDetails userDetails, Model model) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		model.addAttribute("customer", customer);
		model.addAttribute("passwordForm", new ChangePasswordDTO());

		return "customer/change-password";
	}

//=======================================Update Password==========================================================================================================
	
	@PostMapping("/update-password")
	public String updatePassword(@Valid @ModelAttribute("passwordForm") ChangePasswordDTO passwordDTO,

			BindingResult result,

			@AuthenticationPrincipal CustomerUserDetails userDetails,

			Model model, RedirectAttributes redirectAttributes) {

		Long userId = userDetails.getUser().getUserId();

		Customer customer = customerService.getCustomerByUserId(userId);

		// Check whether new password and confirmation match
		if (!passwordDTO.getNewPassword().equals(passwordDTO.getConfirmPassword())) {

			result.rejectValue("confirmPassword", "password.mismatch",
					"New password and confirm password do not match");
		}

		if (result.hasErrors()) {
			model.addAttribute("customer", customer);
			return "customer/change-password";
		}

		try {

			userService.changePassword(userId, passwordDTO.getCurrentPassword(), passwordDTO.getNewPassword());

			redirectAttributes.addFlashAttribute("successMessage", "Your password was changed successfully.");

			return "redirect:/customer/profile";

		} catch (PasswordChangeException e) {

			model.addAttribute("customer", customer);
			model.addAttribute("passwordError", e.getMessage());

			return "customer/change-password";
		}
	}
	
//=======================================Payment History==========================================================================================================
	
	@GetMapping("/payments")
	public String paymentHistory(
	        @AuthenticationPrincipal CustomerUserDetails userDetails,
	        Model model) {

	    Long userId = userDetails.getUser().getUserId();

	    Customer customer = customerService.getCustomerByUserId(userId);

	    List<Payment> payments =
	            paymentService.getCustomerPaymentHistory(
	                    customer.getCustomerId());

	    BigDecimal totalCollection = payments.stream()
	            .map(Payment::getTotalAmount)
	            .filter(Objects::nonNull)
	            .reduce(BigDecimal.ZERO, BigDecimal::add);

	    model.addAttribute("customer", customer);
	    model.addAttribute("payments", payments);
	    model.addAttribute("totalPayments", payments.size());
	    model.addAttribute("totalCollection", totalCollection);

	    return "customer/payment-history";
	}
	
	
}