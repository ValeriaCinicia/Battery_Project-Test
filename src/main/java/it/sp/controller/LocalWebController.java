package it.sp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;


import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.Optional;
import it.sp.model.Credentials;
import it.sp.model.Review;
import it.sp.model.SpecificheBatteria;
import it.sp.model.User;
import it.sp.service.CellaService;
import it.sp.service.CredentialsService;
import it.sp.service.LamierinoService;
import it.sp.service.ReviewService;

import static it.sp.model.Credentials.ADMIN;

import java.util.ArrayList;
	
	
	@Controller
	public class LocalWebController {
		@Autowired
		private CredentialsService credentialsService;
	
		@Autowired
		private ReviewService reviewService;
	
		@Autowired
		private LamierinoService lamierinoService;
	
		@Autowired
		private CellaService cellaService;
	
	
		@GetMapping("/")
		public String home(Model model) {
			model.addAttribute("review", new Review());
			model.addAttribute("ultimeRecensioni", reviewService.getUltimeTre());
			Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
			if (authentication instanceof AnonymousAuthenticationToken) {
	
				return "index";
			} 
			Object principal = authentication.getPrincipal();
			String usernameOrEmail = null;
	
			if (principal instanceof UserDetails userDetails) {
				// Login tradizionale
				usernameOrEmail = userDetails.getUsername();
			} else if (principal instanceof OAuth2User oauthUser) {
				// Login OAuth2 (es. GitHub)
				String email = oauthUser.getAttribute("email");
				String login = oauthUser.getAttribute("login");
				usernameOrEmail = (email != null) ? email : login + "@github.local";
			}
	
			Credentials credentials = credentialsService.getCredentialsByUsername(usernameOrEmail);
	
			if (credentials == null || credentials.getUser() == null) {
				// Utente autenticato ma non ancora salvato nel DB
				model.addAttribute("nomeUtente", "Guest");
				return "index"; // oppure potresti fare redirect a pagina di registrazione
			}
	
			String nomeUtente = credentials.getUser().getName();
			model.addAttribute("nomeUtente", nomeUtente);
			
			if (credentials.getRole().equals(ADMIN)) {
				model.addAttribute("nomeUtente", credentials.getUser().getName());
				return "admin/indexAdmin";
			} else {
				model.addAttribute("nomeUtente", credentials.getUser().getName());
				return "index";
			}
	
	}
	
	
		@GetMapping("/build")
		public String build(Model model) {
			Optional<Credentials> optionalCreds = credentialsService.getAuthenticatedUserCredentials();
	
			if (optionalCreds.isPresent()) {
				User user = optionalCreds.get().getUser();
				model.addAttribute("user", user);
			} else {
				model.addAttribute("user", null); 
			}
	
			model.addAttribute("specifiche", new SpecificheBatteria()); // DEVE essere sempre presente
	
			return "build";
		}
	
	@GetMapping("/catalogo")
	public String catalogo(Model model) {
		model.addAttribute("celle", cellaService.findAll());
		model.addAttribute("lamierini", lamierinoService.findAll());
		return "catalogo";
	}
	
	@GetMapping("/login") // era necessario per Spring Security mantenere login
	public String login() {
		return "login"; // restituisce il file page4.html
	}
	
//	@GetMapping("/proposte")
//	public String mostraPaginaProposte(Model model) {
//		model.addAttribute("proposte", new ArrayList<>());
//		return "proposte";  
//	}
	
	
	
	
	
	}
