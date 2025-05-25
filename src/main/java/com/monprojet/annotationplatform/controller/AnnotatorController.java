package com.monprojet.annotationplatform.controller;

import com.monprojet.annotationplatform.model.CoupleTexte;
import com.monprojet.annotationplatform.model.Dataset;
import com.monprojet.annotationplatform.model.TacheAnnotation;
import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.service.AnnotationTaskService;
import com.monprojet.annotationplatform.service.DatasetService;
import com.monprojet.annotationplatform.service.UtilisateurService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.Collections;
import java.util.Comparator; // Importer Comparator si tu tries
import java.util.Map;


@Controller
@RequestMapping("/annotator")
// Optionnel: @PreAuthorize("hasRole('ANNOTATOR')")
public class AnnotatorController {

    private final AnnotationTaskService annotationTaskService;
    private final UtilisateurService utilisateurService;
    private final DatasetService datasetService;

    public AnnotatorController(AnnotationTaskService annotationTaskService, UtilisateurService utilisateurService, DatasetService datasetService) {
        this.annotationTaskService = annotationTaskService;
        this.utilisateurService = utilisateurService;
        this.datasetService = datasetService;
    }

    // --- workflow Annotateur ---

    // ANNOTATEUR : Liste des Datasets affectés
    @GetMapping("/datasets")
    public String listAnnotatorDatasets(
            @RequestParam(required = false) String search,
            Model model, 
            RedirectAttributes redirectAttributes) {
        Utilisateur annotateur = getCurrentAuthenticatedUser(redirectAttributes);
        if (annotateur == null) {
            return "redirect:/logout";
        }
        List<Dataset> datasets = annotationTaskService.getDatasetsAssignedToAnnotator(annotateur);
        
        // Filter datasets by search term if provided
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            datasets = datasets.stream()
                    .filter(dataset -> dataset.getNomDataset().toLowerCase().contains(searchLower))
                    .collect(Collectors.toList());
        }
        
        model.addAttribute("annotateur", annotateur);
        model.addAttribute("datasets", datasets);
        model.addAttribute("search", search); // Add search term to model for form persistence
        
        // Calculate completion percentages
        Map<Long, Double> annotatorCompletionPercentages = new java.util.HashMap<>();
        List<TacheAnnotation> allTasks = annotationTaskService.getTasksByAnnotateurAndStatut(annotateur, null);
        for (Dataset dataset : datasets) {
            long total = allTasks.stream().filter(t -> t.getCoupleTexte().getDataset().getId().equals(dataset.getId())).count();
            long completed = allTasks.stream().filter(t -> t.getCoupleTexte().getDataset().getId().equals(dataset.getId()) && "COMPLETED".equals(t.getStatut())).count();
            double percent = (total == 0) ? 0.0 : (double) completed * 100 / total;
            annotatorCompletionPercentages.put(dataset.getId(), percent);
        }
        model.addAttribute("annotatorCompletionPercentages", annotatorCompletionPercentages);
        model.addAttribute("pageTitle", "Mes Datasets");
        
        return "annotator/datasetList";
    }

    // ANNOTATEUR : Liste des Tâches pour un Dataset spécifique
    @GetMapping("/datasets/{datasetId}/tasks")
    public String listAnnotatorTasksForDataset(
            @PathVariable("datasetId") Long datasetId,
            @RequestParam(defaultValue = "0") int page,
            Model model, 
            RedirectAttributes redirectAttributes) {
        Utilisateur annotateur = getCurrentAuthenticatedUser(redirectAttributes);
        if (annotateur == null) {
            return "redirect:/logout";
        }
        try {
            Dataset dataset = datasetService.getDatasetById(datasetId);
            List<TacheAnnotation> allPendingTasks = annotationTaskService.getTasksByAnnotatorAndDatasetAndStatut(annotateur, dataset, "PENDING");
            
            // Pagination logic
            int pageSize = 6;
            int totalTasks = allPendingTasks.size();
            int totalPages = (int) Math.ceil((double) totalTasks / pageSize);
            
            // Ensure page is within bounds
            if (page < 0) page = 0;
            if (page >= totalPages && totalPages > 0) page = totalPages - 1;
            
            // Get the sublist for current page
            int start = page * pageSize;
            int end = Math.min(start + pageSize, totalTasks);
            List<TacheAnnotation> pendingTasks = allPendingTasks.subList(start, end);

            model.addAttribute("annotateur", annotateur);
            model.addAttribute("dataset", dataset);
            model.addAttribute("tasks", pendingTasks);
            
            // Add pagination attributes
            model.addAttribute("currentPage", page);
            model.addAttribute("totalPages", totalPages);
            model.addAttribute("totalTasks", totalTasks);

            return "annotator/tasks";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Dataset non trouvé : " + e.getMessage());
            return "redirect:/annotator/datasets";
        }
    }


    // ANNOTATEUR : Afficher la page d'annotation pour une tâche
    // Gère la navigation Suivant/Précédent dans le contexte du dataset courant
    @GetMapping("/annotate/{taskId}")
    public String showAnnotationPage(@PathVariable("taskId") Long taskId, Model model, RedirectAttributes redirectAttributes) {
        Utilisateur annotateur = getCurrentAuthenticatedUser(redirectAttributes);
        if (annotateur == null) {
            return "redirect:/logout";
        }
        try {
            TacheAnnotation task = annotationTaskService.getTaskById(taskId);

            // --- Vérifications ---
            if (!task.getAnnotateur().getId().equals(annotateur.getId())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Vous n'avez pas accès à cette tâche.");
                return "redirect:/annotator/datasets"; // Rediriger vers sa liste de datasets
            }
            // Rediriger vers la tâche suivante si déjà complétée DANS LE MEME DATASET
            if ("COMPLETED".equals(task.getStatut())) {
                redirectAttributes.addFlashAttribute("successMessage", "Cette tâche est déjà complétée.");
                Dataset currentDataset = task.getCoupleTexte().getDataset();
                return findNextPendingTaskInDatasetAndRedirect(annotateur, currentDataset, taskId, redirectAttributes); // Redirige vers la tâche suivante du même dataset
            }

            // --- Préparer les données pour la vue ---
            CoupleTexte couple = task.getCoupleTexte();
            Dataset dataset = couple.getDataset(); // Le dataset de la tâche

            List<String> classesPossibles = Arrays.asList(dataset.getClasses().split(";"));

            model.addAttribute("task", task);
            model.addAttribute("couple", couple);
            model.addAttribute("dataset", dataset); // Passe le dataset pour accéder à son ID et revenir à la liste des tâches du dataset
            model.addAttribute("classesPossibles", classesPossibles);


            // --- Logique pour les boutons Précédent/Suivant DANS LE DATASET ---
            // Récupérer TOUTES les tâches PENDING de cet annotateur POUR CE DATASET.
            List<TacheAnnotation> allPendingTasksInDataset = annotationTaskService.getTasksByAnnotatorAndDatasetAndStatut(annotateur, dataset, "PENDING");

            // OPTIONNEL: Trier cette liste si l'ordre est important (par ID de couple, ID de tâche, etc.)
            Collections.sort(allPendingTasksInDataset, Comparator.comparing(t -> t.getCoupleTexte().getId())); // Tri par ID du couple texte (souvent un bon ordre)
            // Collections.sort(allPendingTasksInDataset, Comparator.comparing(TacheAnnotation::getId)); // Tri par ID de la tâche


            Long previousTaskId = null;
            Long nextTaskId = null;

            // Trouver l'index de la tâche courante dans cette liste triée et spécifique au dataset
            int currentIndex = -1;
            for (int i = 0; i < allPendingTasksInDataset.size(); i++) {
                if (allPendingTasksInDataset.get(i).getId().equals(taskId)) {
                    currentIndex = i;
                    break;
                }
            }

            // Déterminer les IDs précédent et suivant à partir de l'index
            if (currentIndex > 0) {
                previousTaskId = allPendingTasksInDataset.get(currentIndex - 1).getId();
            }

            if (currentIndex != -1 && currentIndex < allPendingTasksInDataset.size() - 1) {
                nextTaskId = allPendingTasksInDataset.get(currentIndex + 1).getId();
            }

            model.addAttribute("previousTaskId", previousTaskId);
            model.addAttribute("nextTaskId", nextTaskId);
            // L'ID du dataset est déjà dans ${dataset.id}

            return "annotator/annotate"; // Vue pour la page d'annotation

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Tâche non trouvée : " + e.getMessage());
            return "redirect:/annotator/datasets"; // Rediriger vers la liste des datasets de l'annotateur en cas d'erreur grave
        }
    }


    // ANNOTATEUR : Traiter la soumission d'une annotation
    // Gère la redirection Suivant DANS LE MEME DATASET
    @PostMapping("/annotate/{taskId}")
    public String submitAnnotation(@PathVariable("taskId") Long taskId,
                                   @RequestParam("classeChoisie") String classeChoisie,
                                   @RequestParam(value = "nextTask", required = false) boolean nextTask,
                                   // On n'a plus besoin de datasetId en RequestParam car on peut le récupérer via la tâche
                                   RedirectAttributes redirectAttributes) {

        Utilisateur annotateur = getCurrentAuthenticatedUser(redirectAttributes);
        if (annotateur == null) {
            return "redirect:/logout";
        }

        try {
            // Sauvegarder l'annotation et marquer la tâche comme complétée
            TacheAnnotation completedTask = annotationTaskService.saveAnnotation(taskId, classeChoisie);
            Dataset currentDataset = completedTask.getCoupleTexte().getDataset(); // Récupère le dataset de la tâche

            redirectAttributes.addFlashAttribute("successMessage", "Annotation sauvegardée pour la tâche " + taskId + ".");

            // --- Logique de redirection après soumission ---
            if (nextTask) {
                // Tenter de trouver la prochaine tâche non complétée DANS LE MEME DATASET et y rediriger
                return findNextPendingTaskInDatasetAndRedirect(annotateur, currentDataset, taskId, redirectAttributes);

            } else {
                // Si juste "Valider", rediriger vers la liste des tâches du dataset
                return "redirect:/annotator/datasets/" + currentDataset.getId() + "/tasks"; // Redirige vers la liste des tâches du dataset
            }


        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de l'enregistrement de l'annotation: " + e.getMessage());
            return "redirect:/annotator/annotate/" + taskId;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur inattendue est survenue: " + e.getMessage());
            return "redirect:/annotator/annotate/" + taskId;
        }
    }

    // --- Méthodes utilitaires ---

    // Méthode helper pour récupérer l'utilisateur connecté complet
    private Utilisateur getCurrentAuthenticatedUser(RedirectAttributes redirectAttributes) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal() instanceof String && authentication.getPrincipal().equals("anonymousUser")) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vous n'êtes pas connecté.");
            return null;
        }
        String currentPrincipalName = authentication.getName(); // C'est le login
        Optional<Utilisateur> annotateurOptional = utilisateurService.findUserByLogin(currentPrincipalName);
        if (annotateurOptional.isEmpty()) {
            System.err.println("ERREUR GRAVE: Utilisateur authentifié non trouvé en base de données: " + currentPrincipalName);
            redirectAttributes.addFlashAttribute("errorMessage", "Impossible de récupérer vos informations utilisateur.");
            return null;
        }
        return annotateurOptional.get();
    }

    // Méthode helper pour trouver la prochaine tâche non complétée DANS LE MEME DATASET et rediriger
    private String findNextPendingTaskInDatasetAndRedirect(Utilisateur annotateur, Dataset dataset, Long currentTaskId, RedirectAttributes redirectAttributes) {
        // Récupérer les tâches PENDING pour cet annotateur DANS CE DATASET
        List<TacheAnnotation> allPendingTasksInDataset = annotationTaskService.getTasksByAnnotatorAndDatasetAndStatut(annotateur, dataset, "PENDING");


        Collections.sort(allPendingTasksInDataset, Comparator.comparing(TacheAnnotation::getId)); // Tri simple par ID de tâche


        // Chercher la première tâche dans la liste triée dont l'ID est strictement supérieur à l'ID de la tâche courante
        TacheAnnotation nextPendingTask = null;
        for (TacheAnnotation task : allPendingTasksInDataset) {
            if (task.getId() > currentTaskId) { // Trouve la première tâche *après* la tâche courante dans l'ordre trié
                nextPendingTask = task;
                break; // Trouvé la suivante, on sort
            }
        }


        // Rediriger
        if (nextPendingTask != null) {
            return "redirect:/annotator/annotate/" + nextPendingTask.getId(); // Rediriger vers la prochaine tâche PENDING trouvée
        } else {
            // Si aucune tâche avec un ID supérieur n'a été trouvée dans la liste PENDING, c'était la dernière (ou la dernière dans l'ordre trié)
            redirectAttributes.addFlashAttribute("successMessage", "Vous avez complété toutes les tâches en attente pour le dataset '" + dataset.getNomDataset() + "' !");
            return "redirect:/annotator/datasets/" + dataset.getId() + "/tasks"; // Rediriger vers la liste des tâches du dataset (qui devrait être vide)
        }
    }

}