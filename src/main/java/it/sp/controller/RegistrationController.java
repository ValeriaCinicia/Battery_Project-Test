
package it.sp.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import it.sp.model.User;
import it.sp.service.AuthService;
import jakarta.validation.Valid;

@Controller
public class RegistrationController {

	@Autowired
	private AuthService authService;

	// Mostra la pagina di registrazione
	@GetMapping("/signUp")
	public String signUp(Model model) {
		model.addAttribute("user", new User()); // th:object nel form
		model.addAttribute("isOidc", false);    //variabile booleana che indica se l’utente è stato registrato tramite un provider OIDC invece che manualmente  
		return "signUp"; // carica signUp.html
	}

	// Gestisce la registrazione
	@PostMapping("/register")
	public String register(@Valid @ModelAttribute("user") User user,
			BindingResult bindingResult,
			@RequestParam("password") String password,
			Model model) {
		if (bindingResult.hasErrors()) {
			model.addAttribute("isOidc", false);
			return "signUp";
		}

		try {
			authService.registerStandardUser(user, password);
			return "redirect:/login?registered";
		} catch (RuntimeException e) {
			if (e.getMessage().toLowerCase().contains("email")) {
				model.addAttribute("emailExists", true);
			}
			model.addAttribute("registrationError", e.getMessage());
			model.addAttribute("isOidc", false);
			return "signUp";
		}
	}

}
