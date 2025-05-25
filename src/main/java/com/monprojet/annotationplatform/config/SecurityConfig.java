package com.monprojet.annotationplatform.config;

import com.monprojet.annotationplatform.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity; // Utilisé pour les annotations @PreAuthorize

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private CustomUserDetailsService customUserDetailsService;


    public SecurityConfig(CustomUserDetailsService customUserDetailsService) {
        this.customUserDetailsService = customUserDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**").permitAll() // Permettre l'accès à la page de login, aux ressources statiques et à la page d'accueil pour tout le monde
                        .requestMatchers("/admin/**").hasRole("ADMIN") // Seuls les utilisateurs avec le rôle ADMIN peuvent accéder aux URL commençant par /admin/
                        .anyRequest().authenticated() // Toutes les autres requêtes nécessitent une authentification
                )
                .formLogin(formLogin -> formLogin
                        .loginPage("/login") // Spécifie l'URL de la page de connexion personnalisée
                        .defaultSuccessUrl("/accueil", true) // URL vers laquelle rediriger après une connexion réussie (true force la redirection même si l'utilisateur demandait une page spécifique avant)
                        .permitAll() // Permettre l'accès à la page de connexion pour tout le monde
                )
                .logout(logout -> logout
                        .logoutUrl("/logout") // L'URL pour se déconnecter (Spring Security gère le POST par défaut)
                        .logoutSuccessUrl("/login?logout") // URL vers laquelle rediriger après une déconnexion réussie
                        .permitAll() // Permettre l'accès à l'URL de déconnexion pour tout le monde
                )
                .csrf(csrf -> csrf
                        .disable()  // Désactiver temporairement CSRF pour debugging
                );

        return http.build();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // Utilisation de l'algorithme BCrypt (fortement recommandé)
    }


}