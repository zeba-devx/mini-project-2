/**
 * @author Zeba T A
 * @purpose AdminCraneController handles requests related to crane management in the admin dashboard, including adding, editing, and deleting crane details.
 * @since 2026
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

import com.luminar.entity.Crane;
import com.luminar.exception.CraneException;
import com.luminar.service.CraneService;
import com.luminar.service.CraneTypeService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminCraneController {

	private final CraneService craneService;
	private final CraneTypeService craneTypeService;

	// Constructor injection for the required services
	
	public AdminCraneController(CraneService craneService, CraneTypeService craneTypeService) {
		this.craneService = craneService;
		this.craneTypeService = craneTypeService;
	}
//=====================================================================================================================================================

	@GetMapping("/cranes")
	public String cranesPage(Model model) {
		model.addAttribute("cranes", craneService.getAllCranes());
		return "cranes/crane-page";
	}
	
//=====================================================================================================================================================
	
	@GetMapping("/add-crane")
	public String addCrane(Model model) {

		model.addAttribute("crane", new Crane());
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("pageTitle", "Add Crane");
		model.addAttribute("formAction", "/admin/save-crane");

		return "cranes/add-edit-crane-form";
	}

//=====================================================================================================================================================

	@PostMapping("/save-crane")
	public String saveCrane(@Valid @ModelAttribute("crane") Crane crane, BindingResult bindingResult, Model model) {

		if (bindingResult.hasErrors()) {
			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
			model.addAttribute("pageTitle", "Add Crane");
			model.addAttribute("formAction", "/admin/save-crane");

			return "cranes/add-edit-crane-form";
		}
		try {

			craneService.saveCraneDetails(crane);

		} catch (CraneException e) {

			bindingResult.reject("crane.error", e.getMessage());
			model.addAttribute("pageTitle", "Add Crane");
			model.addAttribute("formAction", "/admin/save-crane");
			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());

			return "cranes/add-edit-crane-form";
		}

		return "redirect:/admin/cranes";

	}
//=====================================================================================================================================================

	@GetMapping("/edit-crane/{id}")
	public String editCrane(@PathVariable Long id, Model model) {
		Crane crane = craneService.getCraneById(id);

		model.addAttribute("crane", crane);
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("pageTitle", "Edit Crane");
		model.addAttribute("formAction", "/admin/update-crane");

		return "cranes/add-edit-crane-form";

	}
//=====================================================================================================================================================s

	@PostMapping("/update-crane")
	public String updateCrane(@Valid @ModelAttribute("crane") Crane crane, BindingResult bindingResult, Model model) {

		if (bindingResult.hasErrors()) {

			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
			model.addAttribute("pageTitle", "Edit Crane");
			model.addAttribute("formAction", "/admin/update-crane");

			return "cranes/add-edit-crane-form";

		}

		try {
			craneService.updateCraneDetails(crane);
		} catch (CraneException e) {
			bindingResult.reject("crane.error", e.getMessage());
			model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
			model.addAttribute("pageTitle", "Edit Crane");
			model.addAttribute("formAction", "/admin/update-crane");

			return "cranes/add-edit-crane-form";
		}

		return "redirect:/admin/cranes";
	}

	@GetMapping("delete-crane/{id}")
	public String deletaCrane(@PathVariable Long id) {
		craneService.deleteCraneDetails(id);

		return "redirect:/admin/cranes";
	}
//=====================================================================================================================================================

}
