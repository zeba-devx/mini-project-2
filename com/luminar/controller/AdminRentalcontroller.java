/**
 * @author Zeba T A
 * @purpose AdminRentalController class is used to handle the rental related operations by admin.
 * @since 2026
 */
package com.luminar.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.luminar.dto.CraneOptionDTO;
import com.luminar.dto.RentalFormDTO;
import com.luminar.entity.Rental;
import com.luminar.exception.RentalException;
import com.luminar.service.CraneService;
import com.luminar.service.CraneTypeService;
import com.luminar.service.CustomerService;
import com.luminar.service.RentalService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminRentalcontroller {

	private final RentalService rentalService;
	private final CustomerService customerService;
	private final CraneTypeService craneTypeService;
	private final CraneService craneService;

	// Constructor injection for the required services
	
	public AdminRentalcontroller(RentalService rentalService, CustomerService customerService,
			CraneTypeService craneTypeService, CraneService craneService) {
		this.rentalService = rentalService;
		this.customerService = customerService;
		this.craneTypeService = craneTypeService;
		this.craneService = craneService;
	}

//===========================================Rentals==========================================================================================================
	@GetMapping("/rentals")
	public String rentalPage(Model model) {
		model.addAttribute("rentals", rentalService.getAllRentals());

		return "rentals/rental-page";
	}

//=======================================Add Rentals==========================================================================================================

	@GetMapping("/add-rentals")
	public String addRental(Model model) {
		model.addAttribute("rentalForm", new RentalFormDTO());
		model.addAttribute("customers", customerService.getAllCustomers());
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());

		return "rentals/add-rental-form";
	}

//=======================================Get Available Cranes==========================================================================================================

	@GetMapping("/available-cranes/{typeId}")
	@ResponseBody
	public List<CraneOptionDTO> getAvailableCranes(@PathVariable Long typeId) {

		return craneService.getAvailableCraneByType(typeId);
	}

//=======================================Save Rentals==========================================================================================================
	@PostMapping("/save-rentals")
	public String saveRentals(@Valid @ModelAttribute("rentalForm") RentalFormDTO formDTO, BindingResult bindingResult,
			Model model, RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("customers", customerService.getAllCustomers());
			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());

			return "rentals/add-rental-form";
		}

		try {
			rentalService.saveRentalDetails(formDTO);

			redirectAttributes.addFlashAttribute("successMessage", "Rental created successfully");

			return "redirect:/admin/rentals";

		} catch (RentalException e) {

			bindingResult.reject("rental.error", e.getMessage());
			model.addAttribute("customers", customerService.getAllCustomers());
			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
			return "rentals/add-rental-form";
		}

	}
//=======================================Edit Rentals==========================================================================================================

	@GetMapping("/edit-rental/{id}")
	public String editRental(@PathVariable Long id, Model model) {
		Rental rental = rentalService.getRentalForEdit(id);
		    RentalFormDTO formDTO = new RentalFormDTO();

		    formDTO.setCustomerId(
		            rental.getCustomer().getCustomerId());

		    formDTO.setStartDate(rental.getStartDate());
		    formDTO.setEndDate(rental.getEndDate());

		    formDTO.setCraneIds(
		            rental.getRentalItems()
		                    .stream()
		                    .map(item -> item.getCrane().getCraneId())
		                    .toList()
		    );

		    // Convert existing RentalItems into CraneOptionDTO
		    List<CraneOptionDTO> selectedCraneItems =
		            rental.getRentalItems()
		                    .stream()
		                    .map(item -> new CraneOptionDTO(
		                            item.getCrane().getCraneId(),
		                            item.getCrane().getCraneName(),
		                            item.getCrane().getRegistrationNumber(),
		                            item.getCrane().getCapacity(),
		                            item.getRatePerDay().doubleValue()
		                    ))
		                    .toList();

		    model.addAttribute("rentalForm", formDTO);
		    model.addAttribute("rentalId", id);
		    model.addAttribute("customers",
		            customerService.getAllCustomers());
		    model.addAttribute("craneTypes",
		            craneTypeService.getAllCraneType());
		    model.addAttribute("selectedCraneItems",
		            selectedCraneItems);

		    return "rentals/edit-rental-form";
	}
	
//=======================================Update Rentals==========================================================================================================
	
	@PostMapping("/update-rental/{id}")
	public String updateRental(
	        @PathVariable Long id,
	        @Valid @ModelAttribute("rentalForm") RentalFormDTO formDTO,
	        BindingResult result,
	        Model model,
	        RedirectAttributes redirectAttributes) {

		if (result.hasErrors()) {

	        populateEditRentalModel(id, formDTO, model);

	        return "rentals/edit-rental-form";
	    }

	    try {

	        rentalService.updateRental(id, formDTO);

	        redirectAttributes.addFlashAttribute(
	                "successMessage",
	                "Rental updated successfully");

	        return "redirect:/admin/rentals";

	    } catch (RentalException e) {

	        populateEditRentalModel(id, formDTO, model);

	        model.addAttribute("rentalError", e.getMessage());

	        return "rentals/edit-rental-form";
	    }
	}
	
	private void populateEditRentalModel(
	        Long id,
	        RentalFormDTO formDTO,
	        Model model) {

	    model.addAttribute("rentalId", id);
	    model.addAttribute("rentalForm", formDTO);

	    model.addAttribute("customers",
	            customerService.getAllCustomers());

	    model.addAttribute("craneTypes",
	            craneTypeService.getAllCraneType());

	    List<Long> craneIds = formDTO.getCraneIds();

	    List<CraneOptionDTO> selectedCraneItems =
	            (craneIds == null || craneIds.isEmpty())
	            ? List.of()
	            : craneService.getCraneOptionsByIds(craneIds);

	    model.addAttribute("selectedCraneItems",
	            selectedCraneItems);
	}
	
//=======================================View Rentals==========================================================================================================
	
	@GetMapping("/view-rental/{id}")
	public String viewRental(@PathVariable Long id, Model model) {

	    try {
	        Rental rental = rentalService.getRentalById(id);

	        model.addAttribute("rental", rental);

	        return "rentals/view-rental-page";

	    } catch (RentalException e) {

	        return "redirect:/admin/rentals";
	    }
	}

//=======================================Delete Rentals==========================================================================================================
	
	@PostMapping("/delete-rental/{id}")
	public String deleteRental(
	        @PathVariable Long id,
	        RedirectAttributes redirectAttributes) {

	    try {
	        rentalService.deleteRental(id);

	        redirectAttributes.addFlashAttribute(
	            "successMessage", "Rental deleted successfully");

	    } catch (RentalException e) {

	        redirectAttributes.addFlashAttribute(
	            "errorMessage", e.getMessage());
	    }

	    return "redirect:/admin/rentals";
	}

}
