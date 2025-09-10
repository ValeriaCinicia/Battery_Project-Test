package it.sp.config;

import it.sp.model.Credentials;
import it.sp.service.CredentialsService;
import it.sp.service.CustomOAuth2UserService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;


@Configuration
public class SecurityConfig {

    // Password encoder (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Recupera le credenziali dal servizio personalizzato
    @Bean
    public UserDetailsService userDetailsService(CredentialsService credentialsService) {
        return username -> {
            Credentials credentials = credentialsService.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

            return User.builder()
                    .username(credentials.getUsername())
                    .password(credentials.getPassword())
                    .roles(credentials.getRole()) // es. "USER"
                    .build();
        };
    }

    // Configura provider di autenticazione
    @Bean
    public AuthenticationProvider authenticationProvider(UserDetailsService uds, PasswordEncoder encoder) {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(uds);
        authProvider.setPasswordEncoder(encoder);
        return authProvider;
    }

 // Configura la catena di sicurezza
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
            AuthenticationProvider authProvider,
            CustomOAuth2UserService oAuth2UserService) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .authenticationProvider(authProvider)
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/", "/catalogo", "/login", "/signUp", "/register", "/proposte",
                                "/css/**", "/js/**", "/images/**", "/celle", "/cella/**", "/lamierino/**", "/lamierini", "/allReviewOnlyView")
                        .permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/celle").permitAll()
                        .anyRequest().authenticated())
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll())
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/login")
                        .userInfoEndpoint(userInfo -> userInfo.userService(oAuth2UserService))
                        .defaultSuccessUrl("/", true))
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .permitAll());

        return http.build();
    }
}
