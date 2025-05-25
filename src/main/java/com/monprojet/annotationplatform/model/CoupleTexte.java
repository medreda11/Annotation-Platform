package com.monprojet.annotationplatform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*; 
@Entity
@Table(name = "couple_textes") // Nom de la table
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CoupleTexte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false) // text1, utiliser type TEXT
    private String text1;

    @Column(columnDefinition = "TEXT", nullable = false) // text2, utiliser type TEXT
    private String text2;

    // Relation Many-to-One avec Dataset
    // Plusieurs CoupleTexte appartiennent à un seul Dataset
    @ManyToOne(fetch = FetchType.LAZY) // Chargement paresseux
    @JoinColumn(name = "dataset_id", nullable = false) // Clé étrangère dans la table couple_textes
    private Dataset dataset; // Référence vers le Dataset parent

    // --- Constructeur utile pour créer un couple sans spécifier le Dataset tout de suite ---
    public CoupleTexte(String text1, String text2) {
        this.text1 = text1;
        this.text2 = text2;
    }
}