package com.monprojet.annotationplatform.service;

import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.repository.UtilisateurRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User; // La classe User de Spring Security
import org.springframework.security.core.userdetails.UserDetails; // L'interface UserDetails de Spring Security
import org.springframework.security.core.userdetails.UserDetailsService; // L'interface UserDetailsService de Spring Security
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private UtilisateurRepository utilisateurRepository;

    public CustomUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        // Chercher l'utilisateur dans notre base de données par son login ET s'il est activé
        Optional<Utilisateur> utilisateurOptional = utilisateurRepository.findByLoginAndEnabled(login, true); // Utilise la nouvelle méthode

        if (utilisateurOptional.isEmpty()) {
            // Lancer une exception si l'utilisateur n'est pas trouvé OU s'il est inactif
            // Spring Security traduira cela en échec d'authentification.
            throw new UsernameNotFoundException("Utilisateur non trouvé ou inactif avec le login : " + login);
        }

        Utilisateur utilisateur = utilisateurOptional.get();

        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + utilisateur.getRole().getNomRole())); // Ex: ROLE_ADMIN ou ROLE_ANNOTATOR

        // Retourner un objet UserDetails de Spring Security
        // Le mot de passe stocké dans l'objet Utilisateur est déjà haché
        return new User(utilisateur.getLogin(), utilisateur.getPassword(), authorities);
    }
}