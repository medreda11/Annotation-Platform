package com.monprojet.annotationplatform;

import com.monprojet.annotationplatform.model.Role;
import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.repository.RoleRepository;
import com.monprojet.annotationplatform.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

// Cette classe sera exécutée au démarrage de l'application
@Configuration // Indique que c'est une classe de configuration
public class DatabaseInitializer {

    // Injecter les repositories et le password encoder
    private final RoleRepository roleRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder; // Injecter l'encodeur de mot de passe

    public DatabaseInitializer(RoleRepository roleRepository, UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Créer un bean CommandLineRunner
    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            // Créer les rôles s'ils n'existent pas déjà
            if (roleRepository.findByNomRole("ADMIN") == null) {
                Role adminRole = new Role(null, "ADMIN"); // L'ID sera généré automatiquement
                roleRepository.save(adminRole);
                System.out.println("Rôle ADMIN créé.");
            }

            if (roleRepository.findByNomRole("ANNOTATOR") == null) {
                Role annotatorRole = new Role(null, "ANNOTATOR");
                roleRepository.save(annotatorRole);
                System.out.println("Rôle ANNOTATOR créé.");
            }

            // Créer un utilisateur ADMIN par défaut s'il n'existe pas déjà
            if (utilisateurRepository.findByLogin("admin").isEmpty()) {
                Role adminRole = roleRepository.findByNomRole("ADMIN");
                // Utiliser le passwordEncoder pour hacher le mot de passe avant de l'enregistrer !
                Utilisateur adminUser = new Utilisateur("Super", "Admin", "admin", passwordEncoder.encode("admin"), adminRole, true); // Ajouter true
                utilisateurRepository.save(adminUser);
                System.out.println("Utilisateur ADMIN créé (login: admin, mdp: admin).");
            }

            // Tu peux ajouter ici d'autres utilisateurs ANNOTATOR par défaut si tu veux
            // Exemple :
            /*
            if (utilisateurRepository.findByLogin("annotateur1").isEmpty()) {
                Role annotatorRole = roleRepository.findByNomRole("ANNOTATOR");
                Utilisateur annotator1 = new Utilisateur("Nom1", "Prenom1", "annotateur1", passwordEncoder.encode("pass1"), annotatorRole);
                utilisateurRepository.save(annotator1);
                System.out.println("Utilisateur ANNOTATOR créé (login: annotateur1, mdp: pass1).");
            }
             */
        };
    }
}