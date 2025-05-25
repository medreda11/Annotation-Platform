package com.monprojet.annotationplatform.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor; // Peut nécessiter un ajustement ou un constructeur spécifique

import jakarta.persistence.*; // Utilise jakarta.persistence.* pour Spring Boot 3+
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "utilisateurs")
@Data // Lombok: Getters, Setters, toString, equals, hashCode
@NoArgsConstructor // Lombok: Constructeur sans arguments (nécessaire pour JPA)
// @AllArgsConstructor // Attention: si tu ajoutes des champs, @AllArgsConstructor de Lombok inclura tous les champs.
// Il peut être plus sûr de définir tes propres constructeurs si tu veux plus de contrôle.
// Pour l'instant, restons simple avec @Data et NoArgsConstructor, et ajoutons les constructeurs spécifiques dont on a besoin.
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, unique = true)
    private String login;

    @Column(nullable = false)
    private String password; // Sera stocké crypté

    @ManyToOne // Un utilisateur a un seul rôle
    @JoinColumn(name = "role_id", nullable = false) // Clé étrangère vers la table roles
    private Role role;

    @Column(nullable = false) // Champ pour la suppression logique
    private boolean enabled = true; // Par défaut, un nouvel utilisateur est actif

    // --- Constructeurs ---
    // Constructeur sans ID, utile pour créer un nouvel utilisateur (login/password)
    public Utilisateur(String nom, String prenom, String login, String password, Role role) {
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.password = password;
        this.role = role;
        this.enabled = true; // Assurer qu'il est actif par défaut
    }

    // Constructeur pour la création via le formulaire Admin (password auto-généré/encodé dans le service)
    // Ce constructeur pourrait être utilisé si tu veux passer des valeurs au service
    // et que le service complète le reste (password, role lookup).
    // Mais il est souvent plus simple que le service reçoive les champs de base et crée l'objet Utilisateur lui-même.
    // On garde le constructeur précédent et celui-ci pour l'exemple si nécessaire.
    // public Utilisateur(String nom, String prenom, String login, Role role) {
    //     this.nom = nom;
    //     this.prenom = prenom;
    //     this.login = login;
    //     this.role = role;
    //     this.enabled = true;
    //     // Le mot de passe sera défini par le service après encodage
    // }


    // Note sur AllArgsConstructor: Si tu le gardes, il inclura 'enabled'.
    // Exemple: public Utilisateur(Long id, String nom, String prenom, String login, String password, Role role, boolean enabled)
    // Si tu utilises ce constructeur, tu devras explicitement passer 'true' pour 'enabled' lors de la création initiale.
    // Pour l'initializer, c'est ok. Pour d'autres cas, @Data + NoArgsConstructor + constructeurs spécifiques est flexible.
    // Gardons AllArgsConstructor mais soyons conscients de son utilisation.

    public Utilisateur(Long id, String nom, String prenom, String login, String password, Role role, boolean enabled) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }

    // Pour l'initializer, utilisons le constructeur sans ID et définissons enabled
    public Utilisateur(String nom, String prenom, String login, String password, Role role, boolean enabled) {
        this.nom = nom;
        this.prenom = prenom;
        this.login = login;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }
}