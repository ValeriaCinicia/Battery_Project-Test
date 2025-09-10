package it.sp.controller;

import static it.sp.model.Credentials.ADMIN;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import it.sp.model.Credentials;
import it.sp.model.Review;
import it.sp.model.User;
import it.sp.service.CredentialsService;
import it.sp.service.ReviewService;
import it.sp.service.UserService;

import jakarta.validation.Valid;

import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private CredentialsService credentialsService;

    
    //per salvataggio recensione
    @PostMapping("/review")
    public String nuovaReview(@Valid @ModelAttribute("review") Review review,
                              BindingResult result,
                              @AuthenticationPrincipal UserDetails currentUser,
                              Model model) {

    	if (result.hasErrors()) {
            model.addAttribute("review", review);
            model.addAttribute("ultimeRecensioni", reviewService.getUltimeTre());

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Object principal = authentication.getPrincipal();
            String nomeUtente = "";

            if (principal instanceof UserDetails userDetails) {
                Credentials credentials = credentialsService.getCredentials(userDetails.getUsername());
                if (credentials != null && credentials.getUser() != null) {
                    nomeUtente = credentials.getUser().getName();
                    model.addAttribute("nomeUtente", nomeUtente);
                    if (credentials.getRole().equals(Credentials.ADMIN)) {
                        return "admin/indexAdmin";
                    }
                }
            } else if (principal instanceof OAuth2User oauthUser) {
                String email = oauthUser.getAttribute("email");
                String login = oauthUser.getAttribute("login");
                String usernameOrEmail = (email != null) ? email : login + "@github.local";

                Credentials credentials = credentialsService.getCredentialsByUsername(usernameOrEmail);
                if (credentials != null && credentials.getUser() != null) {
                    nomeUtente = credentials.getUser().getName();
                    model.addAttribute("nomeUtente", nomeUtente);
                    if (credentials.getRole().equals(Credentials.ADMIN)) {
                        return "admin/indexAdmin";
                    }
                }
            }

            return "index";
        }

    	// Ottenere l'utente autenticato
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        String usernameOrEmail;

        if (principal instanceof UserDetails userDetails) {
            usernameOrEmail = userDetails.getUsername();
        } else if (principal instanceof OAuth2User oauthUser) {
            String email = oauthUser.getAttribute("email");
            String login = oauthUser.getAttribute("login");
            usernameOrEmail = (email != null) ? email : login + "@github.local";
        } else {
            throw new RuntimeException("Tipo di autenticazione non gestito.");
        }

        Credentials credentials = credentialsService.getCredentialsByUsername(usernameOrEmail);
        if (credentials == null || credentials.getUser() == null) {
            throw new RuntimeException("Utente non trovato: " + usernameOrEmail);
        }

        User autore = credentials.getUser();
        review.setAutore(autore);
        reviewService.save(review);

        return "redirect:/";
    }
    
    @GetMapping("admin/allReview")
    public String getRecensioni(Model model) {
        List<Review> tutte = reviewService.findAll();
        if(tutte!=null && !tutte.isEmpty()) {
        	model.addAttribute("tutteRecensioni", tutte);
        }
        
        return "admin/allReview";
    }
    
    @GetMapping("/deleteRev/{id}")
    public String delete(@PathVariable("id") Long reviewId, Model model,RedirectAttributes redirectAttributes) {
    	Review review = reviewService.findById(reviewId);
    	User user = review.getAutore();
    	user.getReviews().remove(review);
    	this.reviewService.delete(review);
    	List <Review> all = reviewService.findAll();
    	redirectAttributes.addFlashAttribute("successDelete", "Review successfully deleted.");
    	return "redirect:/admin/allReview";
    }
    
    @GetMapping("/allReviewOnlyView")
    public String allReviewForUser(Model model) {
        List<Review> tutte = reviewService.findAll();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username;



        if (tutte != null && !tutte.isEmpty()) {
            /*
             * Optional<Credentials> optionalCreds =
             * credentialsService.getAuthenticatedUserCredentials();
             */

            if (authentication instanceof OAuth2AuthenticationToken oauthToken) {
                Map<String, Object> attributes = oauthToken.getPrincipal().getAttributes();
                String email = (String) attributes.get("email");
                String login = (String) attributes.get("login");

                username = (email != null) ? email : login + "@github.local";
            } else {
                username = authentication.getName(); // login tradizionale
            }

            Credentials optionalCreds = credentialsService.getCredentialsByUsername(username);

            if (optionalCreds!=null) {
                System.out.println("test");
                User currentUser = optionalCreds.getUser();

                List<Review> mie = new ArrayList<>();
                List<Review> altre = new ArrayList<>();

                for (Review r : tutte) {
                    if (r.getAutore() != null && r.getAutore().equals(currentUser)) {
                        mie.add(r);
                    } else {
                        altre.add(r);
                    }
                }

                model.addAttribute("mieRecensioni", mie);
                model.addAttribute("altreRecensioni", altre);
            } else {
                model.addAttribute("altreRecensioni", tutte);
            }
        }

        return "allReviewOnlyView";
    }

    
    

}




