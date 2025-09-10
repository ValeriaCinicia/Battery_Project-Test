package it.sp.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.stereotype.Service;

import it.sp.model.Credentials;
import it.sp.model.User;
import it.sp.repository.CredentialsRepository;
import jakarta.transaction.Transactional;

@Service
public class CredentialsService {

    private static final Logger logger = LoggerFactory.getLogger(CredentialsService.class);

    @Autowired
    private CredentialsRepository credentialsRepository;

    //@Autowired
    //private PasswordEncoder passwordEncoder;

    public Optional<Credentials> findByUsername(String username) {
        return credentialsRepository.findByUsername(username);
    }
    
    public Credentials getCredentialsByUsername(String username) {
        return credentialsRepository.findByUsername(username).orElse(null);
    }


    public void save(Credentials credentials) {
        //credentials.setPassword(passwordEncoder.encode(credentials.getPassword()));
        this.credentialsRepository.save(credentials);
    }

    @Transactional
    public Credentials getCredentials(String username) {
        return this.credentialsRepository.findByUsername(username).orElse(null);
    }

    public Optional<Credentials> getAuthenticatedUserCredentials() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            Credentials credentials = null;

            if (principal instanceof UserDetails userDetails) {
                String username = userDetails.getUsername();
                logger.info("Attempting to retrieve credentials for UserDetails with username: {}", username);
                credentials = credentialsRepository.findByUsername(username).orElse(null);
            } else if (principal instanceof DefaultOidcUser oidcUser) {
                String email = oidcUser.getEmail();
                logger.info("Attempting to retrieve credentials for OIDC user with email: {}", email);
                credentials = credentialsRepository.findByUsername("USERNAMEof" + email).orElse(null);
            }

            if (credentials != null) {
                logger.info("Credentials found for user.");
            } else {
                logger.warn("Credentials not found for the authenticated user.");
            }

            return Optional.ofNullable(credentials);
        } else {
            logger.warn("No authenticated user found.");
        }

        return Optional.empty();
    }

	public List<Credentials> getAllCredentials() {
		return (List<Credentials>) credentialsRepository.findAll();
	}
}