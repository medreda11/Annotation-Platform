package com.monprojet.annotationplatform.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity // Indique que cette classe est une entité JPA et sera mappée à une table de base de données
@Table(name = "roles") // Spécifie le nom de la table dans la base de données (optionnel si le nom de la classe correspond)
@Data // Annotation Lombok pour générer getters, setters, toString, equals et hashCode
@NoArgsConstructor // Annotation Lombok pour générer un constructeur sans arguments
@AllArgsConstructor // Annotation Lombok pour générer un constructeur avec tous les arguments
public class Role {

    @Id // Indique que ce champ est la clé primaire de l'entité
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Indique que la clé primaire est auto-générée par la base de données
    private Long id;

    @Column(nullable = false, unique = true) // Mappe ce champ à une colonne. nullable=false signifie que la colonne ne peut pas être NULL. unique=true signifie que chaque valeur doit être unique.
    private String nomRole; // Par exemple: "ADMIN_ROLE", "ANNOTATOR_ROLE"

}
