package com.monprojet.annotationplatform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*; // Utilise jakarta.persistence.* pour Spring Boot 3+

@Entity
@Table(name = "taches_annotation") // Nom de la table
@Data // Lombok: Getters, Setters, toString, equals, hashCode
@NoArgsConstructor // Lombok: Constructeur sans arguments (nécessaire pour JPA)
@AllArgsConstructor // Lombok: Constructeur avec tous les arguments
public class TacheAnnotation {

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrémentée
    private Long id;

    // Relation Many-to-One avec Utilisateur (l'annotateur assigné)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "annotateur_id", nullable = false) // Clé étrangère vers la table utilisateurs
    private Utilisateur annotateur;

    // Relation Many-to-One avec CoupleTexte (le couple à annoter)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "couple_texte_id", nullable = false) // Clé étrangère vers la table couple_textes
    private CoupleTexte coupleTexte;

    @Column(nullable = false)
    private String statut = "PENDING"; // Statut de la tâche (PENDING, COMPLETED, SKIPPED, etc.)

    // On peut ajouter d'autres champs si nécessaire, par exemple:
    // private String annotation; // Stocker l'annotation directement ici ou dans une autre entité (Annotation)
    // private LocalDateTime dateCompletion; // Date de complétion

    // Note: L'entité Annotation (séparée de TacheAnnotation) est mentionnée dans le diagramme Modèle de données.
    // Une TacheAnnotation représente L'ACTION à faire (Annotateur X doit annoter Couple Y).
    // Une Annotation représente LE RESULTAT de cette action (Annotateur X a donné la classe Z pour Couple Y).
    // Pour l'instant, TacheAnnotation suffit pour l'affectation et la liste des tâches.
    // On ajoutera l'entité Annotation plus tard quand on implémentera l'interface Annotateur.

    // Constructeur utile pour créer une tâche à partir de l'annotateur et du couple
    public TacheAnnotation(Utilisateur annotateur, CoupleTexte coupleTexte) {
        this.annotateur = annotateur;
        this.coupleTexte = coupleTexte;
        this.statut = "PENDING"; // Toujours commencer comme pending
    }
}