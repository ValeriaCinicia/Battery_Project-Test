package it.sp.service;

import java.time.LocalDate;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.user.*;
import org.springframework.stereotype.Service;

import it.sp.model.Credentials;
import it.sp.model.User;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    @Autowired
    private UserService userService;

    @Autowired
    private CredentialsService credentialsService;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = super.loadUser(userRequest);
        String rawEmail = oauthUser.getAttribute("email");
        String githubLogin = oauthUser.getAttribute("login");
        String fullName = oauthUser.getAttribute("name"); // es: "Carlo Adduce"
        final String email = (rawEmail != null) ? rawEmail : githubLogin + "@github.local";

        userService.findByEmailOptional(email).orElseGet(() -> {
            String name = githubLogin;
            String surname = "GitHub";

            if (fullName != null && fullName.trim().contains(" ")) {
                String[] parts = fullName.trim().split(" ", 2);
                name = parts[0];
                surname = parts[1];
            } else if (fullName != null) {
                name = fullName.trim(); // fallback: nome solo
            }

            User newUser = new User();
            newUser.setEmail(email);
            newUser.setName(name);
            newUser.setSurname(surname);
            newUser.setBirthDate(LocalDate.now().minusDays(1)); // oppure null
            userService.save(newUser);

            Credentials creds = new Credentials();
            creds.setUsername(email);
            creds.setPassword(UUID.randomUUID().toString());
            creds.setRole(Credentials.USER);
            creds.setUser(newUser);
            credentialsService.save(creds);

            return newUser;
        });

        return oauthUser;
    }
}