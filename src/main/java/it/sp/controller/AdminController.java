package it.sp.controller;

import it.sp.model.Credentials;
import it.sp.service.CredentialsService;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private CredentialsService credentialsService;

    @GetMapping("/users")
    public String getAllUsers(Model model) {
        List<Credentials> allCredentials = credentialsService.getAllCredentials();
        model.addAttribute("credentialsList", allCredentials);
        model.addAttribute("size", allCredentials.size());
        return "admin/users";
    }
    
    

}
