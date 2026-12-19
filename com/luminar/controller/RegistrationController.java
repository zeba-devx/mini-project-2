/**
 * @author Zeba T A
 * @purpose RegistrationController class is used to handle the registration related operations.
 * @Since 2026
 */
package com.luminar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.luminar.dto.RegistrationForm;
import com.luminar.service.RegistrationService;
import com.luminar.service.UserService;

@Controller
public class RegistrationController {

	private final RegistrationService registrationService;

	// Constructor injection for RegistrationService 
	
	public RegistrationController(RegistrationService registrationService, UserService userService) {
		this.registrationService = registrationService;
	
	}
//=======================================Registration==========================================================================================================
	@GetMapping("/")
	public String loginPage() {
		return "auth/login";
	}

//=======================================Registration==========================================================================================================
	
	@GetMapping("/registration")
	public String registationPage(Model model) {
		model.addAttribute("registrationForm", new RegistrationForm());
		return "auth/registration";
	}

//=======================================Save Registration==========================================================================================================
	@PostMapping("/register")
	public String saveRegistration(@ModelAttribute("registrationForm") RegistrationForm registrationForm ,BindingResult result) {
		if(result.hasErrors()) {
			return "redirect:/";
		}
		registrationService.saveRegistrationDetails(registrationForm);
		return "redirect:/?registered";
	}
	
}
