
package it.sp.service;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.sp.model.Credentials;
import it.sp.model.User;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private CredentialsService credentialsService;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String encodePassword(String password) {
        return this.passwordEncoder.encode(password);
    }
    
    @Transactional
    public void registerStandardUser(User user, String password) {
        if (credentialsService.findByUsername(user.getEmail()).isPresent()) {
            logger.warn("Tentativo di registrazione con email già esistente: {}", user.getEmail());
            throw new RuntimeException("Utente già registrato con questa email.");
        }

        Credentials credentials = new Credentials();
        credentials.setUser(user);
        credentials.setRole(Credentials.USER);
        credentials.setUsername(user.getEmail());
        credentials.setPassword(passwordEncoder.encode(password));

        userService.save(user);
        credentialsService.save(credentials);
        logger.info("Utente registrato con successo: {}", user.getEmail());
    }
}
