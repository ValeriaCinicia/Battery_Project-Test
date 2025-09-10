package it.sp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.sp.model.SpecificheBatteria;
import it.sp.model.User;
import it.sp.service.CredentialsService;
import it.sp.service.SpecificheBatteriaService;
import it.sp.service.UserService;
import jakarta.validation.Valid;

@Controller
public class SpecificheBatteriaController {
	
	@Autowired
    private CredentialsService credentialsService;
	@Autowired
    private UserService userService;
	@Autowired
    private SpecificheBatteriaService specificheBatteriaService;
	
	
	
	
	@PostMapping("/newSpecifiche")
	public String saveSpecs(@Valid @ModelAttribute("specifiche") SpecificheBatteria specifiche, BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (result.hasErrors()) {
			model.addAttribute("specifiche", specifiche);
	        return "build"; 
	    }
		credentialsService.getAuthenticatedUserCredentials().ifPresent(credentials -> {
			User user = credentials.getUser(); 
			specificheBatteriaService.save(specifiche);
	    	userService.updateSpecs(user.getId(), specifiche.getId());
	    	model.addAttribute("user", user);
		   
	    });
	    return "redirect:proposte"; 
	}
}
