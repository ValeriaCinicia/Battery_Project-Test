package it.sp.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.sp.model.Credentials;
import it.sp.model.PropostaIA;

import it.sp.model.User;
import it.sp.service.CredentialsService;
import it.sp.service.PropostaIAService;

import it.sp.service.UserService;


@Controller
public class ProposteSalvateController {

   
    
    @Autowired
    private PropostaIAService propostaService;
    @Autowired
    private UserService userService;
    
    @Autowired
    private CredentialsService credentialsService;
    
    
    
    @GetMapping("/profile/salvate")
    public String getProposteSalvate(@RequestParam(name = "nome", required = false) String nome,
            Model model) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }

        String username;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String email = (String) attributes.get("email");
            String login = (String) attributes.get("login");

            username = (email != null) ? email : login + "@github.local";
        } else {
            username = authentication.getName(); // login tradizionale
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(username);

        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("Utente non trovato per: " + username);
        }

        User currentUser = credentials.getUser();

        List<PropostaIA> proposteSalvate;

        if (nome != null && !nome.isEmpty()) {
            proposteSalvate = propostaService.getProposteSalvateByNome(currentUser, nome);
            model.addAttribute("searchTerm", nome);
        } else {
            proposteSalvate = propostaService.getProposteByUser(currentUser);
        }

        model.addAttribute("proposte", proposteSalvate);
        return "profile/salvate";
    }


    
    @PostMapping("/profile/proposte/{id}/modifica-nome")
    public String modificaNomeProposta(@PathVariable Long id,
            @RequestParam String nuovoNome,
            @AuthenticationPrincipal UserDetails userDetails) {
        Optional<PropostaIA> opt = propostaService.findById(id);
        if (opt.isPresent()) {
            PropostaIA proposta = opt.get();
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }

        String username;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String email = (String) attributes.get("email");
            String login = (String) attributes.get("login");

            username = (email != null) ? email : login + "@github.local";
        } else {
            username = authentication.getName(); // login tradizionale
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(username);

        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("Utente non trovato per: " + username);
        }

        User currentUser = credentials.getUser();

            // Sicurezza: consenti la modifica solo se è l'utente proprietario
            if (proposta.getUtente() != null && proposta.getUtente().getId().equals(currentUser.getId())) {
                proposta.setNome(nuovoNome);
                propostaService.save(proposta);
            }
        }
        return "redirect:/profile/salvate";
    }
    
    @PostMapping("/proposte/{id}/rimuovi")
    public String rimuoviProposta(@PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails,
            RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return "redirect:/login";
        }

        String username;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String email = (String) attributes.get("email");
            String login = (String) attributes.get("login");

            username = (email != null) ? email : login + "@github.local";
        } else {
            username = authentication.getName(); // login tradizionale
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(username);

        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("Utente non trovato per: " + username);
        }

        User currentUser = credentials.getUser();
        PropostaIA proposta = propostaService.findById(id).orElse(null);

        if (proposta != null && currentUser != null && currentUser.equals(proposta.getUtente())) {
            proposta.setUtente(null);
            propostaService.save(proposta);
            redirectAttributes.addFlashAttribute("successMessage", "Proposal successfully removed.");
        }

        return "redirect:/profile/salvate";

    }







    
}