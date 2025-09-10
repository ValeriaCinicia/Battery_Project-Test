
package it.sp.controller;

import it.sp.dto.PasswordChangeDTO;
import it.sp.model.Credentials;
import it.sp.model.Review;
import it.sp.model.User;
import it.sp.service.CredentialsService;
import it.sp.service.ReviewService;
import it.sp.service.UserService;

import static it.sp.model.Credentials.ADMIN;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;

import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import java.util.Map;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserService userService;
    @Autowired
    private ReviewService reviewService;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private CredentialsService credentialsService;
    
    
    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal OAuth2User oauthUser, Model model) {
        String username = oauthUser.getAttribute("login");
        String email = oauthUser.getAttribute("email"); // può essere null se non pubblico

        model.addAttribute("username", username);
        model.addAttribute("email", email != null ? email : "Email non pubblica");
        return "profile/view";
    }
    
 // Visualizza il profilo
    @GetMapping
    public String viewProfile(Authentication authentication, Model model) {
        String username;

        if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
            Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
            String rawEmail = (String) attributes.get("email");
            String githubLogin = (String) attributes.get("login");

            username = (rawEmail != null) ? rawEmail : githubLogin + "@github.local";
        } else {
            username = authentication.getName(); // login tradizionale
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(username);

        if (credentials == null) {
            throw new RuntimeException("Credentials not found for the given username: " + username);
        }

        User currentUser = credentials.getUser();

        if (credentials.getRole().equals(Credentials.ADMIN)) {
            model.addAttribute("user", currentUser);
            return "profile/profileAdmin/viewAdmin";
        } else {
            model.addAttribute("user", currentUser);
            model.addAttribute("reviews", currentUser.getReviews());
            return "profile/view";
        }
    }

    // Mostra il form di modifica
    @GetMapping("/edit")
    public String editProfile(Principal principal, Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object authPrincipal = authentication.getPrincipal();
        String usernameOrEmail;
        boolean isOAuthUser = false;

        if (authPrincipal instanceof UserDetails userDetails) {
            usernameOrEmail = userDetails.getUsername();
        } else if (authPrincipal instanceof OAuth2User oauthUser) {
            String email = oauthUser.getAttribute("email");
            String login = oauthUser.getAttribute("login");
            usernameOrEmail = (email != null) ? email : login + "@github.local";
            isOAuthUser = true;
        } else {
            throw new RuntimeException("Authentication not recognized.");
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(usernameOrEmail);
        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("User not found: " + usernameOrEmail);
        }

        User currentUser = credentials.getUser();

        model.addAttribute("user", currentUser);
        model.addAttribute("passwordForm", new PasswordChangeDTO());
        model.addAttribute("isOAuthUser", isOAuthUser);
        return "profile/edit";
    }

    
    // Salva il profilo aggiornato
    @PostMapping("/edit")
    public String updateProfile(@Valid @ModelAttribute("user") User formUser,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {
    	// Recupera l'utente autenticato
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
    	if (result.hasErrors()) {
    	    model.addAttribute("passwordForm", new PasswordChangeDTO());

    	    // Ricalcola isOAuthUser per la view
    	    boolean isOAuthUser = authentication.getPrincipal() instanceof OAuth2User;
    	    model.addAttribute("isOAuthUser", isOAuthUser);

    	    return "profile/edit";
    	}
        
        Object authPrincipal = authentication.getPrincipal();
        String usernameOrEmail;

        if (authPrincipal instanceof UserDetails userDetails) {
            usernameOrEmail = userDetails.getUsername();
        } else if (authPrincipal instanceof OAuth2User oauthUser) {
            String email = oauthUser.getAttribute("email");
            String login = oauthUser.getAttribute("login");
            usernameOrEmail = (email != null) ? email : login + "@github.local";
        } else {
            throw new RuntimeException("Failed to identify the authenticated user.");
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(usernameOrEmail);
        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("User not found: " + usernameOrEmail);
        }

        User existingUser = credentials.getUser();

        // Aggiorna solo i campi modificabili
        existingUser.setName(formUser.getName());
        existingUser.setSurname(formUser.getSurname());
        existingUser.setBirthDate(formUser.getBirthDate());
        // email non modificabile

        userService.save(existingUser);

        redirectAttributes.addFlashAttribute("successMessage", "Profile details successfully updated!");
        return "redirect:/profile";
    }


    @GetMapping("/reviews/delete/{id}")
    public String deleteReview(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
    	Review review = reviewService.findById(id);
        User user = review.getAutore();
        //this.reviewService.deleteById(id);
        
        if (review != null && review.getAutore().equals(user)) {
            reviewService.deleteById(id);
        }
        redirectAttributes.addFlashAttribute("deleteMessage", "Review successfully deleted.");

        return "redirect:/profile";
    }

    @GetMapping("/password")
    public String showPasswordChangeForm(Model model) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Object principal = auth.getPrincipal();

        // Se l'utente è autenticato con OAuth2, fai redirect
        if (principal instanceof OAuth2User) {
            return "redirect:/profile";
        }
        
        model.addAttribute("passwordForm", new PasswordChangeDTO());
        return "profile/changePassword";
    }

    @PostMapping("/password")
    public String changePassword(
            @Valid @ModelAttribute("passwordForm") PasswordChangeDTO form,
            BindingResult result,
            Principal principal,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userService.getUserByEmail(principal.getName());
        Credentials credentials = credentialsService.getCredentialsByUsername(user.getEmail());

     // Verifica la password attuale solo se il campo non è vuoto e senza errori di validazione
        if (!result.hasFieldErrors("oldPassword") && 
            !passwordEncoder.matches(form.getOldPassword(), credentials.getPassword())) {
            result.rejectValue("oldPassword", "error.passwordForm", "Current password is incorrect");
        }

        // Verifica che le nuove coincidano solo se entrambi sono stati compilati
        if (!result.hasFieldErrors("newPassword") && 
            !result.hasFieldErrors("confirmPassword") &&
            !form.getNewPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.passwordForm", "Passwords do not match");
        }


        if (result.hasErrors()) {
            model.addAttribute("user", user); 
            return "profile/edit";
        }

        // Aggiorna la password (criptata)
        credentials.setPassword(passwordEncoder.encode(form.getNewPassword()));
        credentialsService.save(credentials);
        redirectAttributes.addFlashAttribute("successMessage", "Password successfully updated!");
        return "redirect:/profile?passwordUpdated";
    }
    
    

}
