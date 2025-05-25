package com.monprojet.annotationplatform.service;

import com.monprojet.annotationplatform.model.Dataset;
import com.monprojet.annotationplatform.model.CoupleTexte;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

// Interface pour la gestion des datasets
public interface DatasetService {

    // ADMIN : Crée un dataset à partir d'un fichier uploadé
    Dataset createDataset(String nomDataset, String description, String classes, MultipartFile file) throws IOException, IllegalArgumentException;

    // ADMIN : Récupère TOUS les datasets (pourrait être utile pour un affichage admin spécifique, ou on liste juste les actifs)
    // List<Dataset> getAllDatasets(); // Optionnel si on liste juste les actifs

    // ADMIN : Récupère TOUS les datasets ACTIFS
    List<Dataset> getAllEnabledDatasets(); // Nouvelle méthode (remplace potentiellement getAllDatasets)

    // ADMIN : Récupère un dataset par ID (actif ou inactif, pour les détails par exemple)
    Dataset getDatasetById(Long id) throws IllegalArgumentException;

    // ADMIN : Active ou désactive logiquement un dataset
    Dataset toggleDatasetStatus(Long id) throws IllegalArgumentException; // Nouvelle méthode

    // ADMIN : Récupère les couples d'un dataset avec pagination
    Page<CoupleTexte> getDatasetCouplesWithPagination(Long datasetId, Pageable pageable);

    // Tu pourras ajouter d'autres méthodes ici plus tard
    // void deleteDatasetPermanently(Long id); // Suppression physique (dangereux!)

}