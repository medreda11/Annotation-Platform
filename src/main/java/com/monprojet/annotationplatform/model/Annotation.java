package com.monprojet.annotationplatform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*; // Utilise jakarta.persistence.* pour Spring Boot 3+
import java.time.LocalDateTime; // Pour la date et l'heure de l'annotation

@Entity
@Table(name = "annotations") // Nom de la table dans la base de données
@Data // Lombok: Getters, Setters, toString, equals, hashCode
@NoArgsConstructor // Lombok: Constructeur sans arguments (nécessaire pour JPA)
@AllArgsConstructor // Lombok: Constructeur avec tous les arguments
public class Annotation {

    @Id // Clé primaire
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-incrémentée par la base de données
    private Long id;

    // Relation Many-to-One avec TacheAnnotation
    // Chaque annotation est le résultat d'une tâche spécifique.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tache_annotation_id", nullable = false, unique = true) // Clé étrangère vers la table taches_annotation
    // 'unique = true' assure qu'une tâche n'a qu'une seule annotation associée.
    private TacheAnnotation tacheAnnotation;

    @Column(nullable = false)
    private String classeChoisie; 

    @Column(nullable = false)
    private LocalDateTime dateAnnotation;

    public Annotation(TacheAnnotation tacheAnnotation, String classeChoisie) {
        this.tacheAnnotation = tacheAnnotation;
        this.classeChoisie = classeChoisie;
        this.dateAnnotation = LocalDateTime.now(); 
    }
}