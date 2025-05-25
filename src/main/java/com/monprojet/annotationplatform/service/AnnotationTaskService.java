package com.monprojet.annotationplatform.service;

// ... autres imports ...
import com.monprojet.annotationplatform.model.Dataset;
import com.monprojet.annotationplatform.model.TacheAnnotation;
import com.monprojet.annotationplatform.model.Utilisateur;

import java.util.List;
import java.util.Map;

public interface AnnotationTaskService {

    // ... méthodes ADMIN existantes ...
    List<TacheAnnotation> assignAnnotatorsToDataset(Long datasetId, List<Long> annotatorIds) throws IllegalArgumentException;
    List<Utilisateur> getAnnotatorsAssignedToDataset(Long datasetId) throws IllegalArgumentException;
    double getDatasetCompletionPercentage(Long datasetId) throws IllegalArgumentException;
    Map<Long, Double> getDatasetsCompletionPercentage(List<Dataset> datasets);

    // --- NOUVELLE METHODE POUR L'EXPORT (ADMIN) ---
    // Génère le contenu CSV des annotations pour un dataset
    byte[] exportAnnotationsToCsv(Long datasetId) throws IllegalArgumentException; // Nouvelle méthode

    // --- NOUVELLES METHODES POUR LES STATISTIQUES ---
    List<TacheAnnotation> getAllTasks();
    List<TacheAnnotation> getTasksByStatut(String statut);

    // ... méthodes ANNOTATEUR existantes ...
    TacheAnnotation getTaskById(Long taskId) throws IllegalArgumentException;
    List<TacheAnnotation> getTasksByAnnotateurAndStatut(Utilisateur annotateur, String statut);
    TacheAnnotation saveAnnotation(Long taskId, String classeChoisie) throws IllegalArgumentException, IllegalStateException;
    List<Dataset> getDatasetsAssignedToAnnotator(Utilisateur annotateur);
    List<TacheAnnotation> getTasksByAnnotatorAndDatasetAndStatut(Utilisateur annotateur, Dataset dataset, String statut);
}