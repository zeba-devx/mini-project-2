/**
 * @author Zeba T A
 * @purpose AdminCraneTypeController handles requests related to crane type management in the admin dashboard, including adding, editing, and viewing crane type details.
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

import com.luminar.entity.CraneType;
import com.luminar.exception.DuplicateCraneTypeException;
import com.luminar.service.CraneService;
import com.luminar.service.CraneTypeService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminCraneTypeController {

	private final CraneTypeService craneTypeService;
	private final CraneService craneService;

	// Constructor injection for the required services
	
	public AdminCraneTypeController(CraneTypeService craneTypeService, CraneService craneService) {
		this.craneTypeService = craneTypeService;
		this.craneService = craneService;

	}
//=====================================================================================================================================================
	@GetMapping("/crane-types")
	public String craneTypePage(Model model) {
		model.addAttribute("craneTypes", craneTypeService.getAllCraneType());
		model.addAttribute("craneCounts", craneTypeService.getCraneCountByType());
		return "cranetype/crane-type-page";
	}

//=======================================================================================================================================================	
	@GetMapping("/add-crane-types")
	public String addCraneTypes(Model model) {
		model.addAttribute("craneType", new CraneType());
		model.addAttribute("pageTitle", "Add Crane Type");
		model.addAttribute("formAction", "/admin/save-crane-type");

		return "cranetype/add-edit-crane-type-form";
	}

//=======================================================================================================================================================
	@PostMapping("/save-crane-type")
	public String saveCraneType(@Valid @ModelAttribute("craneType") CraneType craneType, BindingResult bindingResult,
			Model model) {

		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Add Crane Type");
			model.addAttribute("formAction", "/admin/save-crane-type");
			return "cranetype/add-edit-crane-type-form";
		}

		try {
			craneTypeService.saveCraneTypeDetails(craneType);
		} catch (DuplicateCraneTypeException e) {
			bindingResult.rejectValue("typeName", "duplicate", e.getMessage());

			model.addAttribute("pageTitle", "Add Crane Type");
			model.addAttribute("formAction", "/admin/save-crane-type");

			return "cranetype/add-edit-crane-type-form";
		}
		return "redirect:/admin/crane-types";

	}
	
//=====================================================================================================================================================

	@GetMapping("/edit-crane-types/{id}")
	public String editCraneTypes(@PathVariable Long id, Model model) {

		CraneType existingCrane = craneTypeService.getCraneTypeById(id);
		model.addAttribute("craneType", existingCrane);
		model.addAttribute("pageTitle", "Edit Crane Type");
		model.addAttribute("formAction", "/admin/update-crane-type");

		return "cranetype/add-edit-crane-type-form";

	}
//=====================================================================================================================================================

	@PostMapping("/update-crane-type")
	public String updateCraneType(@Valid @ModelAttribute CraneType craneType, BindingResult bindingResult,
			Model model) {

		if (bindingResult.hasErrors()) {
			model.addAttribute("pageTitle", "Edit Crane Type");
			model.addAttribute("formAction", "/admin/update-crane-type");
			return "cranetype/add-edit-crane-type-form";
		}
		try {
			craneTypeService.updateCraneTypeDetails(craneType);
		} catch (DuplicateCraneTypeException e) {
			bindingResult.rejectValue("typeName", "duplicate", e.getMessage());
			model.addAttribute("pageTitle", "Edit Crane Type");
			model.addAttribute("formAction", "/admin/update-crane-type");

			return "cranetype/add-edit-crane-type-form";
		}

		return "redirect:/admin/crane-types";
	}
//=====================================================================================================================================================
	
	@GetMapping("/view-crane-types/{id}")
	public String viewCraneTypes(@PathVariable Long id, Model model) {

		CraneType craneType = craneTypeService.getCraneTypeById(id);

		model.addAttribute("craneType", craneType);
		model.addAttribute("cranesOfType", craneService.getCraneOfTypeId(id));

		return "cranetype/view-crane-type";
	}
//=====================================================================================================================================================
}
