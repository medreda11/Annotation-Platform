package com.monprojet.annotationplatform.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "datasets")
@Data
@NoArgsConstructor
public class Dataset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nomDataset;

    @Column(nullable = true, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String classes;

    @Column(nullable = false) // Champ pour la suppression logique
    private boolean enabled = true; // Par défaut, un nouveau dataset est actif


    @OneToMany(mappedBy = "dataset", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CoupleTexte> couples = new ArrayList<>();

    // --- Méthodes utilitaires pour gérer la relation bidirectionnelle ---
    public void addCouple(CoupleTexte couple) {
        couples.add(couple);
        couple.setDataset(this);
    }

    public void removeCouple(CoupleTexte couple) {
        couples.remove(couple);
        couple.setDataset(null);
    }

    // --- Constructeurs ---
    // Constructeur pour la création initiale sans ID ni couples (et enabled par défaut)
    public Dataset(String nomDataset, String description, String classes) {
        this.nomDataset = nomDataset;
        this.description = description;
        this.classes = classes;
        this.couples = new ArrayList<>();
        this.enabled = true; // S'assurer que c'est bien true par défaut
    }

    // Constructeur avec tous les champs (si tu gardes @AllArgsConstructor de Lombok, il sera similaire)
    public Dataset(Long id, String nomDataset, String description, String classes, boolean enabled, List<CoupleTexte> couples) {
        this.id = id;
        this.nomDataset = nomDataset;
        this.description = description;
        this.classes = classes;
        this.enabled = enabled;
        this.couples = couples != null ? couples : new ArrayList<>(); // Assurer que la liste est non null
    }
}