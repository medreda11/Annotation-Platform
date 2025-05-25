package com.monprojet.annotationplatform.service;

import com.monprojet.annotationplatform.model.*;
import com.monprojet.annotationplatform.repository.TacheAnnotationRepository;
import com.monprojet.annotationplatform.repository.DatasetRepository;
import com.monprojet.annotationplatform.repository.UtilisateurRepository;
import com.monprojet.annotationplatform.repository.AnnotationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional // Transactionnel pour assurer l'atomicité de l'affectation et autres modifications
public class AnnotationTaskServiceImpl implements AnnotationTaskService {

    private final TacheAnnotationRepository tacheAnnotationRepository;
    private final DatasetRepository datasetRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final RoleService roleService;
    private final AnnotationRepository annotationRepository;

    public AnnotationTaskServiceImpl(TacheAnnotationRepository tacheAnnotationRepository,
                                     DatasetRepository datasetRepository,
                                     UtilisateurRepository utilisateurRepository,
                                     RoleService roleService,
                                     AnnotationRepository annotationRepository) {
        this.tacheAnnotationRepository = tacheAnnotationRepository;
        this.datasetRepository = datasetRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.roleService = roleService;
        this.annotationRepository = annotationRepository;
    }

    // --- ADMIN Methods ---
    @Override
    public List<TacheAnnotation> assignAnnotatorsToDataset(Long datasetId, List<Long> annotatorIds) throws IllegalArgumentException {
        // --- Validation ---
        if (datasetId == null) {
            throw new IllegalArgumentException("L'ID du dataset est obligatoire.");
        }
        if (annotatorIds == null || annotatorIds.isEmpty()) {
            throw new IllegalArgumentException("Aucun annotateur sélectionné pour l'affectation.");
        }

        // Récupérer le dataset
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new IllegalArgumentException("Dataset non trouvé avec l'ID: " + datasetId));

        // Récupérer les annotateurs valides (actifs ANNOTATORs)
        Role annotatorRole = roleService.findRoleByName("ANNOTATOR");
        if (annotatorRole == null) {
            throw new IllegalStateException("Le rôle 'ANNOTATOR' n'est pas configuré. Affectation impossible.");
        }
        List<Utilisateur> annotators = utilisateurRepository.findAllById(annotatorIds);
        List<Utilisateur> validAnnotators = annotators.stream()
                .filter(u -> u != null && u.isEnabled() && u.getRole() != null && u.getRole().getId().equals(annotatorRole.getId()))
                .collect(Collectors.toList());

        if (validAnnotators.isEmpty()) {
            throw new IllegalArgumentException("Aucun des IDs d'annotateurs sélectionnés ne correspond à un annotateur actif valide.");
        }
        if (validAnnotators.size() != annotatorIds.size()) {
            System.err.println("AVERTISSEMENT: Certains IDs d'annotateurs fournis étaient invalides, inactifs ou n'avaient pas le rôle ANNOTATOR.");
        }


        // Récupérer TOUS les couples de textes pour ce dataset
        List<CoupleTexte> allCouples = new ArrayList<>(dataset.getCouples()); // Copie de la liste pour pouvoir la mélanger
        if (allCouples.isEmpty()) {
            throw new IllegalArgumentException("Le dataset ne contient aucun couple de texte à annoter.");
        }

        // --- Nouvelle logique de distribution aléatoire et équitable ---

        // Mélanger aléatoirement la liste de tous les couples
        Collections.shuffle(allCouples, new Random()); // Utilise une nouvelle instance de Random


        List<TacheAnnotation> newTasks = new ArrayList<>();
        int numAnnotators = validAnnotators.size();
        int totalCouples = allCouples.size();
        int tasksCreatedCount = 0;

        // Distribuer les couples mélangés aux annotateurs
        // Chaque annotateur reçoit un sous-ensemble des couples.
        for (int i = 0; i < totalCouples; i++) {
            CoupleTexte currentCouple = allCouples.get(i);
            Utilisateur annotateurPourCeCouple = validAnnotators.get(i % numAnnotators); // Utilise l'opérateur modulo pour distribuer cycliquement


            // Vérifier s'il existe déjà une tâche PENDING ou COMPLETED pour CET ANNOTATEUR et CE COUPLE
            // Si une tâche existe déjà (même complétée), on ne recrée PAS la tâche pour ce couple/annotateur.
            // Cela évite de réassigner le même couple à un annotateur qui l'a déjà vu (ou le verra).
            // Si on voulait permettre la réaffectation après désactivation par exemple, il faudrait affiner cette logique.
            // Pour l'implémentation "division", on ne veut qu'une seule tâche par couple/annotateur.
            if (!tacheAnnotationRepository.existsByAnnotateurAndCoupleTexte(annotateurPourCeCouple, currentCouple)) {
                TacheAnnotation task = new TacheAnnotation(annotateurPourCeCouple, currentCouple);
                newTasks.add(task);
                tasksCreatedCount++;
            } else {
                // Si une tâche existe déjà, ce couple a déjà été affecté à cet annotateur.
                // On pourrait logguer un avertissement ou ajuster la distribution pour trouver un autre couple/annotateur.
                // Pour cette version simple de division, on laisse juste ce couple/annotateur de côté pour cette itération d'affectation.
                System.out.println("INFO: Tâche déjà existante pour annotateur " + annotateurPourCeCouple.getLogin() + " et couple " + currentCouple.getId() + ". Ignoré lors de l'affectation.");
            }
        }

        // --- Sauvegarde des NOUVELLES tâches créées ---
        List<TacheAnnotation> savedTasks = tacheAnnotationRepository.saveAll(newTasks);

        // Note: Le nombre de tâches créées ici ne sera pas nécessairement égal à totalCouples,
        // car on vérifie les doublons existants. Si on affecte le même dataset/annotateurs plusieurs fois,
        // seules les tâches manquantes (si de nouveaux couples ont été ajoutés au dataset) seront créées.
        // Et si on sélectionne 2 annotateurs sur 4, et qu'on réaffecte les 4, il y aura des doublons pour les 2 premiers.
        // La vérification existsByAnnotateurAndCoupleTexte gère cela.

        System.out.println("INFO: Tentative de distribution de " + totalCouples + " couples parmi " + numAnnotators + " annotateurs.");
        System.out.println("INFO: " + tasksCreatedCount + " tâches potentiellement créées (avant vérification existante)."); // Ce n'est pas le nombre exact de tasksSaved.
        System.out.println("INFO: " + savedTasks.size() + " nouvelles tâches enregistrées.");


        return savedTasks; // Retourne la liste des tâches qui ont été effectivement sauvées (les nouvelles)
    }

    @Override
    @Transactional(readOnly = true)
    public List<Utilisateur> getAnnotatorsAssignedToDataset(Long datasetId) throws IllegalArgumentException {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new IllegalArgumentException("Dataset non trouvé avec l'ID: " + datasetId));
        return tacheAnnotationRepository.findDistinctAnnotateursByDataset(dataset);
    }

    //Calcul de l'avancement pour UN dataset ---
    @Override
    @Transactional(readOnly = true)
    public double getDatasetCompletionPercentage(Long datasetId) throws IllegalArgumentException {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new IllegalArgumentException("Dataset non trouvé avec l'ID: " + datasetId));

        long totalTasks = tacheAnnotationRepository.countByCoupleTexte_Dataset(dataset); // Compte total de tâches pour ce dataset

        if (totalTasks == 0) {
            return 0.0; // Retourne 0% si aucune tâche assignée
        }

        long completedTasks = tacheAnnotationRepository.countByCoupleTexte_DatasetAndStatut(dataset, "COMPLETED"); // Compte les tâches complétées

        // Calcul du pourcentage (attention à la division entière)
        return (double) completedTasks * 100 / totalTasks;
    }

    // --- NOUVELLE METHODE : Calcul de l'avancement pour PLUSIEURS datasets ---
    @Override
    @Transactional(readOnly = true)
    public Map<Long, Double> getDatasetsCompletionPercentage(List<Dataset> datasets) {
        Map<Long, Double> completionMap = new HashMap<>();
        if (datasets == null || datasets.isEmpty()) {
            return completionMap; // Retourne une map vide si la liste est vide
        }

        for (Dataset dataset : datasets) {
            long totalTasks = tacheAnnotationRepository.countByCoupleTexte_Dataset(dataset);
            if (totalTasks == 0) {
                completionMap.put(dataset.getId(), 0.0);
            } else {
                long completedTasks = tacheAnnotationRepository.countByCoupleTexte_DatasetAndStatut(dataset, "COMPLETED");
                completionMap.put(dataset.getId(), (double) completedTasks * 100 / totalTasks);
            }
        }
        return completionMap;
    }

    @Override
    @Transactional(readOnly = true) // Opération de lecture seule
    public byte[] exportAnnotationsToCsv(Long datasetId) throws IllegalArgumentException {
        // Valider l'ID du dataset
        if (datasetId == null) {
            throw new IllegalArgumentException("L'ID du dataset est obligatoire pour l'export.");
        }

        // Récupérer les annotations pour ce dataset avec les détails nécessaires (optimisé par JOIN FETCH)
        List<Annotation> annotations = annotationRepository.findByDatasetIdWithDetails(datasetId);

        if (annotations.isEmpty()) {
            // On pourrait retourner un fichier vide ou une indication. Retourner un fichier vide est courant.
            System.out.println("INFO: Aucun annotation trouvée pour le dataset ID " + datasetId + ". Le fichier CSV sera vide.");
        }

        // --- Génération du contenu CSV ---
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(baos, StandardCharsets.UTF_8))) {

            // Écrire l'en-tête CSV (Colonnes: id couple, text1, text2, classe choisie, annotateur login, nom, prenom, date annotation)
            // Les champs text1 et text2 peuvent contenir des virgules. Pour un CSV simple, on peut les entourer de guillemets.
            // Une implémentation plus robuste utiliserait une bibliothèque CSV.
            // Pour cet exemple, on va juste faire un remplacement simple ou entourer de guillemets.
            // Remplaçons les guillemets existants par des doubles guillemets si besoin, puis entourons le champ de guillemets.
            writer.println("couple_id,text1,text2,classe_choisie,annotateur_login,annotateur_nom,annotateur_prenom,date_annotation");

            // Écrire chaque ligne d'annotation
            for (Annotation annotation : annotations) {
                CoupleTexte couple = annotation.getTacheAnnotation().getCoupleTexte();
                Utilisateur annotateur = annotation.getTacheAnnotation().getAnnotateur();

                // Échapper les champs textuels pour CSV (entourer de guillemets, doubler les guillemets internes)
                String text1Escaped = escapeCsvField(couple.getText1());
                String text2Escaped = escapeCsvField(couple.getText2());
                String classeChoisieEscaped = escapeCsvField(annotation.getClasseChoisie());
                String annotateurLoginEscaped = escapeCsvField(annotateur.getLogin());
                String annotateurNomEscaped = escapeCsvField(annotateur.getNom());
                String annotateurPrenomEscaped = escapeCsvField(annotateur.getPrenom());

                // Formatter la date (exemple simple, tu peux utiliser un format plus spécifique)
                String dateAnnotationFormatted = annotation.getDateAnnotation().toString(); // Format ISO 8601 par défaut

                // Écrire la ligne
                writer.printf("%d,%s,%s,%s,%s,%s,%s,%s%n",
                        couple.getId(),                 // ID du couple
                        text1Escaped,                   // Texte 1 (échappé)
                        text2Escaped,                   // Texte 2 (échappé)
                        classeChoisieEscaped,           // Classe choisie (échappée)
                        annotateurLoginEscaped,         // Login annotateur (échappé)
                        annotateurNomEscaped,           // Nom annotateur (échappé)
                        annotateurPrenomEscaped,        // Prénom annotateur (échappé)
                        dateAnnotationFormatted         // Date (format ISO)
                );
            }

            writer.flush(); // S'assurer que tout est écrit dans le ByteArrayOutputStream

        } catch (Exception e) { // Capturer Exception ou RuntimeException si IOException retirée
            // Gérer toute erreur lors de la génération (ex: si ByteArrayOutputStream avait un problème, très improbable)
            // Relancer comme RuntimeException car la signature de la méthode ne déclare pas IOException
            throw new RuntimeException("Erreur lors de la génération du fichier CSV", e);
        }

        return baos.toByteArray(); // Retourne le contenu du CSV en tant que tableau d'octets
    }

    // Méthode utilitaire simple pour échapper un champ pour CSV
    private String escapeCsvField(String field) {
        if (field == null) {
            return ""; // Champ vide pour null
        }
        // Si le champ contient une virgule, un guillemet double, un retour à la ligne, ou un saut de ligne,
        // entourer le champ de guillemets et doubler les guillemets doubles à l'intérieur.
        if (field.contains(",") || field.contains("\"") || field.contains("\n") || field.contains("\r")) {
            // Doubler les guillemets doubles
            String escapedField = field.replace("\"", "\"\"");
            // Entourer de guillemets
            return "\"" + escapedField + "\"";
        } else {
            // Pas besoin d'échappement complexe
            return field;
        }
    }


    // --- ANNOTATEUR Methods ---

    @Override
    @Transactional(readOnly = true)
    public TacheAnnotation getTaskById(Long taskId) throws IllegalArgumentException {
        return tacheAnnotationRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Tâche d'annotation non trouvée avec l'ID: " + taskId));
    }

    // Méthode générique pour récupérer les tâches par annotateur et statut
    @Override
    @Transactional(readOnly = true)
    public List<TacheAnnotation> getTasksByAnnotateurAndStatut(Utilisateur annotateur, String statut) {
        if (annotateur == null) {
            return List.of();
        }
        if (statut == null || statut.trim().isEmpty()) {
            return tacheAnnotationRepository.findByAnnotateur(annotateur);
        }
        return tacheAnnotationRepository.findByAnnotateurAndStatut(annotateur, statut);
    }

    @Override
    public TacheAnnotation saveAnnotation(Long taskId, String classeChoisie) throws IllegalArgumentException, IllegalStateException {
        TacheAnnotation task = getTaskById(taskId); // Peut lever IllegalArgumentException
        if ("COMPLETED".equals(task.getStatut())) {
            throw new IllegalStateException("La tâche d'annotation avec l'ID " + taskId + " est déjà complétée.");
        }
        Dataset dataset = task.getCoupleTexte().getDataset();
        List<String> classesPossibles = Arrays.asList(dataset.getClasses().split(";"));
        if (!classesPossibles.contains(classeChoisie)) {
            throw new IllegalArgumentException("La classe '" + classeChoisie + "' n'est pas une classe valide pour ce dataset.");
        }
        Annotation annotation = new Annotation(task, classeChoisie);
        try {
            annotationRepository.save(annotation);
        } catch (Exception e) {
            throw new IllegalStateException("Impossible d'enregistrer l'annotation pour la tâche " + taskId + ". Une annotation existe peut-être déjà ou une autre erreur est survenue: " + e.getMessage());
        }
        task.setStatut("COMPLETED");
        return task;
    }

    // --- Implémentation des NOUVELLES METHODES POUR LE WORKFLOW ANNOTATEUR ---

    @Override
    @Transactional(readOnly = true)
    public List<Dataset> getDatasetsAssignedToAnnotator(Utilisateur annotateur) {
        if (annotateur == null) {
            return List.of();
        }

        List<TacheAnnotation> tasks = tacheAnnotationRepository.findByAnnotateur(annotateur);

        return tasks.stream()
                .map(task -> task.getCoupleTexte().getDataset()) // Extraire le dataset de chaque tâche
                .distinct() // Ne garder que les datasets uniques
                .collect(Collectors.toList()); // Collecter en liste
    }

    @Override
    @Transactional(readOnly = true)
    public List<TacheAnnotation> getTasksByAnnotatorAndDatasetAndStatut(Utilisateur annotateur, Dataset dataset, String statut) {
        if (annotateur == null || dataset == null) {
            return List.of();
        }
        // Trouver les tâches pour un annotateur ET un dataset spécifique, filtrées par statut
        // Nécessite une méthode dans TacheAnnotationRepository: List<TacheAnnotation> findByAnnotateurAndCoupleTexte_DatasetAndStatut(Utilisateur annotateur, Dataset dataset, String statut);
        return tacheAnnotationRepository.findByAnnotateurAndCoupleTexte_DatasetAndStatut(annotateur, dataset, statut); // AJOUTER cette méthode au Repository
    }

    // --- NOUVELLES METHODES POUR LES STATISTIQUES ---
    @Override
    public List<TacheAnnotation> getAllTasks() {
        return tacheAnnotationRepository.findAll();
    }

    @Override
    public List<TacheAnnotation> getTasksByStatut(String statut) {
        return tacheAnnotationRepository.findByStatut(statut);
    }

}