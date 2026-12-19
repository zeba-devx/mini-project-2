/**
 * @author Zeba T A
 * @purpose AdminCustomerController class is used to handle the customer related operations by admin.
 * @Since 2026
 */
package com.luminar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.luminar.dto.CustomerEditForm;
import com.luminar.dto.RegistrationForm;
import com.luminar.entity.Customer;
import com.luminar.exception.DuplicateEmailException;
import com.luminar.exception.UsernameAlreadyExistsException;
import com.luminar.service.CustomerService;
import com.luminar.service.RegistrationService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminCustomerController {
	
	private final CustomerService customerService;
	private final RegistrationService registrationService;

	// Constructor injection for CustomerService and RegistrationService
	
	public AdminCustomerController(CustomerService customerService, RegistrationService registrationService) {
		this.customerService = customerService;
		this.registrationService = registrationService;
	}
//=================================================================================================================================================

	@GetMapping("/customers")
	public String customerPage(Model model) {
		model.addAttribute("customers", customerService.getAllCustomers());
		return "customers/customer-page";
	}

//=======================================Add Customer==========================================================================================================
	@GetMapping("/add-customer")
	public String addCustomer(Model model) {
		model.addAttribute("customerDetails", new RegistrationForm());
		return "customers/add-customer-form";
	}

//=======================================Save Customer==========================================================================================================
	@PostMapping("/save-customer")
	public String saveCustomer(@Valid @ModelAttribute("customerDetails") RegistrationForm form,BindingResult bindingResult ,Model model) {
		if(bindingResult.hasErrors()) {
			return "customers/add-customer-form";
		}
		
		 try {
		        registrationService.saveRegistrationDetails(form);

		    } catch (UsernameAlreadyExistsException | DuplicateEmailException e) {

		        bindingResult.reject("customer.error", e.getMessage());
		        return "customers/add-customer-form";
		    }

		 return "redirect:/admin/customers";
		
	}
//=======================================Edit Customer==========================================================================================================
	
	@GetMapping("/edit-customer/{id}")
	public String editCustomer(@PathVariable Long id,Model model) {
		Customer customer=customerService.getCustomerById(id);
		
		
		CustomerEditForm form = new CustomerEditForm();

	    form.setCustomerName(customer.getCustomerName());
	    form.setAddress(customer.getAddress());
	    form.setPhone(customer.getPhone());
	    form.setUserEmail(customer.getUser().getUserEmail());
	    form.setUsername(customer.getUser().getUsername());
	    
	    model.addAttribute("formDetails", form);
	    model.addAttribute("customerId", customer.getCustomerId());
	    
		
		return "customers/edit-customer-form";
			
	}

//=======================================Update Customer==========================================================================================================
	
	@PostMapping("/update-customer/{id}")
	public String updateCustomer(@PathVariable Long id,@Valid @ModelAttribute("formDetails") CustomerEditForm form,BindingResult bindingResult,Model model) {
		
		if(bindingResult.hasErrors()) {
			 model.addAttribute("customerId", id);
			 return "customers/edit-customer-form";
		}
		
		customerService.updateCustomerDetails(id,form);
		
		return "redirect:/admin/customers";
		
	}

//=======================================Deactivate Customer==========================================================================================================
	
	@PostMapping("/deactivate-customer/{id}")
	public String decativateCustomerLogin(@PathVariable Long id,Model model) {
		customerService.deactivateCustomer(id);
		
		return "redirect:/admin/customers";
		
	}

//=======================================Activate Customer==========================================================================================================
	
	@PostMapping("/activate-customer/{id}")
	public String activateCustomerLogin(@PathVariable Long id) {
		customerService.activateCustomer(id);
		
		return "redirect:/admin/customers";
	}

//=================================================================================================================================================================
}
