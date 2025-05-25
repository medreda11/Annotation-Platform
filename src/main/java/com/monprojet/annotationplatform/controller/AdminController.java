package com.monprojet.annotationplatform.controller;

import com.monprojet.annotationplatform.model.CoupleTexte;
import com.monprojet.annotationplatform.model.Dataset;
import com.monprojet.annotationplatform.model.Role;
import com.monprojet.annotationplatform.model.TacheAnnotation;
import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.service.DatasetService;
import com.monprojet.annotationplatform.service.RoleService;
import com.monprojet.annotationplatform.service.UtilisateurService;
import com.monprojet.annotationplatform.service.AnnotationTaskService;

import org.springframework.http.HttpHeaders; 
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final DatasetService datasetService;
    private final UtilisateurService utilisateurService;
    private final RoleService roleService;
    private final AnnotationTaskService annotationTaskService;

    public AdminController(DatasetService datasetService, UtilisateurService utilisateurService, RoleService roleService, AnnotationTaskService annotationTaskService) {
        this.datasetService = datasetService;
        this.utilisateurService = utilisateurService;
        this.roleService = roleService;
        this.annotationTaskService = annotationTaskService;
    }


    @GetMapping("/dashboard")
    public String adminDashboard(
            @RequestParam(required = false) String search,
            Model model) {
        List<Dataset> datasets = datasetService.getAllEnabledDatasets();
        
        // Filter datasets by search term if provided
        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase();
            datasets = datasets.stream()
                    .filter(dataset -> dataset.getNomDataset().toLowerCase().contains(searchLower))
                    .collect(Collectors.toList());
        }
        
        model.addAttribute("datasets", datasets);
        model.addAttribute("search", search); // Add search term to model

        // --- Calculer et ajouter l'avancement pour chaque dataset ---
        Map<Long, Double> completionPercentages = annotationTaskService.getDatasetsCompletionPercentage(datasets);
        model.addAttribute("completionPercentages", completionPercentages); // Passer la map au modèle
        
        // Ajouter des statistiques supplémentaires pour le tableau de bord
        int totalUsers = utilisateurService.getAllEnabledUsers().size();
        model.addAttribute("totalUsers", totalUsers);
        
        // Ajouter le nombre total de tâches
        int totalTasks = annotationTaskService.getAllTasks().size();
        model.addAttribute("totalTasks", totalTasks);
        
        // Ajouter le nombre de tâches complétées
        int completedTasks = annotationTaskService.getTasksByStatut("COMPLETED").size();
        model.addAttribute("completedTasks", completedTasks);
        
        // Définir le titre de la page
        model.addAttribute("pageTitle", "Tableau de bord Administrateur");

        return "admin/dashboard";
    }


    @GetMapping("/datasets/create")
    public String showCreateDatasetForm(Model model) {
        return "admin/createDataset";
    }

    @PostMapping("/datasets")
    public String createDataset(@RequestParam("nomDataset") String nomDataset,
                                @RequestParam(value = "description", required = false) String description,
                                @RequestParam("classes") String classes,
                                @RequestParam("file") MultipartFile file,
                                RedirectAttributes redirectAttributes) {

        try {
            Dataset createdDataset = datasetService.createDataset(nomDataset, description, classes, file);
            redirectAttributes.addFlashAttribute("successMessage", "Dataset '" + createdDataset.getNomDataset() + "' créé avec succès !");
            return "redirect:/admin/dashboard";

        } catch (IllegalArgumentException | IOException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la création du dataset: " + e.getMessage());
            // Repopuler les champs si erreur en les ajoutant comme flash attributes
            redirectAttributes.addFlashAttribute("nomDataset", nomDataset);
            redirectAttributes.addFlashAttribute("description", description);
            redirectAttributes.addFlashAttribute("classes", classes);
            // Note: le fichier ne peut pas être repopulé
            return "redirect:/admin/datasets/create";
        }
    }

    // Gère la requête GET /admin/datasets/{id} (UC3-1 - Afficher les détails d'un dataset)
    @GetMapping("/datasets/{id}")
    public String showDatasetDetails(
            @PathVariable("id") Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "7") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        try {
            Dataset dataset = datasetService.getDatasetById(id);
            model.addAttribute("dataset", dataset);

            // Récupérer les couples avec pagination
            Pageable pageable = PageRequest.of(page, size);
            Page<CoupleTexte> couples = datasetService.getDatasetCouplesWithPagination(id, pageable);
            model.addAttribute("couples", couples);

            // Récupérer les annotateurs affectés
            List<Utilisateur> annotateursAffectes = annotationTaskService.getAnnotatorsAssignedToDataset(id);
            model.addAttribute("annotateursAffectes", annotateursAffectes);

            // Calculer et ajouter l'avancement pour CE dataset
            double completionPercentage = annotationTaskService.getDatasetCompletionPercentage(id);
            model.addAttribute("completionPercentage", completionPercentage);

            return "admin/datasetDetails";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/dashboard";
        }
    }


    // --- Gestion des Utilisateurs (UC4) ---

    // Gère la requête GET /admin/users (UC4-1 - Afficher la liste des utilisateurs actifs)
    @GetMapping("/users")
    public String listUsers(Model model) {
        List<Utilisateur> users = utilisateurService.getAllEnabledUsers(); // Récupère seulement les utilisateurs actifs
        model.addAttribute("users", users);
        // On pourrait aussi récupérer les utilisateurs inactifs si on voulait les afficher séparément
        // List<Utilisateur> disabledUsers = utilisateurService.getAllDisabledUsers(); // Il faudrait une méthode pour ça
        return "admin/userList"; // Vue pour la liste des utilisateurs
    }

    // Gère la requête GET /admin/users/create (UC4-4 - Afficher le formulaire de création utilisateur)
    // Modification: Suppression des @ModelAttribute
    @GetMapping("/users/create")
    public String showCreateUserForm(Model model) {
        List<Role> roles = roleService.getAllRoles(); // Récupérer tous les rôles pour le sélecteur
        model.addAttribute("roles", roles);
        // Les flash attributes (nom, prenom, login, roleId) pour la repopulation en cas d'erreur
        // sont automatiquement disponibles dans le modèle.
        return "admin/createUser"; // Vue pour le formulaire de création
    }

    // Gère la requête POST /admin/users (UC4-4 - Traiter la soumission du formulaire création utilisateur)
    @PostMapping("/users")
    public String createUser(@RequestParam("nom") String nom,
                             @RequestParam("prenom") String prenom,
                             @RequestParam("login") String login,
                             @RequestParam("roleId") Long roleId,
                             RedirectAttributes redirectAttributes) {

        try {
            Utilisateur newUser = utilisateurService.createUser(nom, prenom, login, roleId);
            System.out.println("DEBUG: Utilisateur créé: " + newUser.getLogin()); // Log pour confirmation
            // Le mot de passe généré est dans la console/logs du service.
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur '" + newUser.getLogin() + "' créé avec succès.");
            return "redirect:/admin/users"; // Rediriger vers la liste des utilisateurs

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la création de l'utilisateur: " + e.getMessage());
            // Repopuler les champs en les ajoutant comme flash attributes
            redirectAttributes.addFlashAttribute("nom", nom);
            redirectAttributes.addFlashAttribute("prenom", prenom);
            redirectAttributes.addFlashAttribute("login", login);
            redirectAttributes.addFlashAttribute("roleId", roleId); // Repopuler le rôle sélectionné
            return "redirect:/admin/users/create"; // Rediriger vers le formulaire de création
        }
    }

    // Gère la requête GET /admin/users/{id}/edit (UC4-2 - Afficher le formulaire de modification utilisateur)
    @GetMapping("/users/{id}/edit")
    public String showEditUserForm(@PathVariable("id") Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Utilisateur user = utilisateurService.getUserById(id)
                    .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'ID: " + id));

            List<Role> roles = roleService.getAllRoles();
            model.addAttribute("user", user);
            model.addAttribute("roles", roles);

            // Les flash attributes pour la repopulation sont automatiquement disponibles dans le modèle.
            // Pas besoin de les récupérer explicitement avec ModelAttribute ou getAttribute ici,
            // Thymeleaf les trouvera s'ils existent dans le modèle.


            return "admin/editUser"; // Vue pour le formulaire de modification

        } catch (UsernameNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/users"; // Rediriger vers la liste si utilisateur non trouvé
        }
    }

    // Gère la requête POST /admin/users/{id} (UC4-2 - Traiter la soumission du formulaire modification utilisateur)
    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable("id") Long id,
                             @RequestParam("nom") String nom,
                             @RequestParam("prenom") String prenom,
                             @RequestParam("login") String login,
                             @RequestParam("roleId") Long roleId,
                             RedirectAttributes redirectAttributes) {

        try {
            Utilisateur updatedUser = utilisateurService.updateUser(id, nom, prenom, login, roleId);
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur '" + updatedUser.getLogin() + "' mis à jour avec succès.");
            return "redirect:/admin/users"; // Rediriger vers la liste des utilisateurs

        } catch (UsernameNotFoundException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la mise à jour de l'utilisateur: " + e.getMessage());
            // Repopuler les champs et ID pour redirection vers le formulaire d'édition
            // Ajouter les champs comme flash attributes
            redirectAttributes.addFlashAttribute("nom", nom);
            redirectAttributes.addFlashAttribute("prenom", prenom);
            redirectAttributes.addFlashAttribute("login", login);
            redirectAttributes.addFlashAttribute("roleId", roleId);
            // L'ID est dans le path variable, la redirection le conservera
            return "redirect:/admin/users/" + id + "/edit"; // Rediriger vers le formulaire de modification de cet utilisateur
        }
    }

    // Gère la requête POST /admin/users/{id}/toggleStatus (UC4-3 - (Dé)activer un utilisateur)
    @PostMapping("/users/{id}/toggleStatus")
    public String toggleUserStatus(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            Utilisateur user = utilisateurService.toggleUserStatus(id);
            String status = user.isEnabled() ? "activé" : "désactivé";
            redirectAttributes.addFlashAttribute("successMessage", "Utilisateur '" + user.getLogin() + "' a été " + status + ".");
            return "redirect:/admin/users"; // Rediriger vers la liste des utilisateurs

        } catch (UsernameNotFoundException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/users"; // Rediriger vers la liste si utilisateur non trouvé
        }
    }

    // --- Affectation Annotateurs à Dataset (UC3.3) ---
    @GetMapping("/datasets/{id}/assign")
    public String showAssignAnnotatorsForm(@PathVariable("id") Long datasetId, Model model, RedirectAttributes redirectAttributes) {
        try {
            Dataset dataset = datasetService.getDatasetById(datasetId);
            if (dataset.getCouples() == null || dataset.getCouples().isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Ce dataset ne contient aucun couple de texte à annoter.");
                return "redirect:/admin/dashboard";
            }
            List<Utilisateur> annotators = utilisateurService.getAllActiveAnnotators();
            model.addAttribute("dataset", dataset);
            model.addAttribute("annotators", annotators);
            
            // Récupérer la liste des annotateurs déjà affectés et extraire leurs IDs
            List<Utilisateur> alreadyAssignedUsers = annotationTaskService.getAnnotatorsAssignedToDataset(datasetId);
            List<Long> alreadyAssignedIds = alreadyAssignedUsers.stream().map(Utilisateur::getId).collect(Collectors.toList());
            model.addAttribute("alreadyAssignedIds", alreadyAssignedIds);
            
            return "admin/assignAnnotators";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/admin/dashboard";
        }
    }

    @PostMapping("/datasets/{id}/assign")
    public String assignAnnotatorsToDataset(@PathVariable("id") Long datasetId,
                                            @RequestParam(value = "annotatorIds", required = false) List<Long> annotatorIds,
                                            RedirectAttributes redirectAttributes) {

        try {
            if (annotatorIds == null || annotatorIds.isEmpty()) {
                redirectAttributes.addFlashAttribute("errorMessage", "Veuillez sélectionner au moins un annotateur.");
                return "redirect:/admin/datasets/" + datasetId + "/assign";
            }
            List<TacheAnnotation> createdTasks = annotationTaskService.assignAnnotatorsToDataset(datasetId, annotatorIds);

            if (!createdTasks.isEmpty()) {
                redirectAttributes.addFlashAttribute("successMessage", createdTasks.size() + " nouvelles tâches d'annotation ont été créées et assignées.");
            } else {
                redirectAttributes.addFlashAttribute("successMessage", "Tous les annotateurs sélectionnés étaient déjà affectés à ce dataset. Aucune nouvelle tâche créée.");
            }

            return "redirect:/admin/dashboard";

        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de l'affectation: " + e.getMessage());
            if (datasetId != null) {
                return "redirect:/admin/datasets/" + datasetId + "/assign";
            } else {
                return "redirect:/admin/dashboard";
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Une erreur inattendue est survenue lors de l'affectation: " + e.getMessage());
            if (datasetId != null) {
                return "redirect:/admin/datasets/" + datasetId + "/assign";
            } else {
                return "redirect:/admin/dashboard";
            }
        }
    }

    // --- NOUVELLE METHODE : Exporter les annotations d'un dataset (UC4.5) ---
    @GetMapping("/datasets/{id}/export/csv") // Ajout de /csv pour spécifier le format
    public ResponseEntity<byte[]> exportDatasetAnnotationsCsv(@PathVariable("id") Long datasetId, RedirectAttributes redirectAttributes) {
        try {
            // Récupérer le dataset pour le nom du fichier
            Dataset dataset = datasetService.getDatasetById(datasetId);

            // Générer le contenu CSV via le service
            byte[] csvContent = annotationTaskService.exportAnnotationsToCsv(datasetId);

            // --- Configurer la réponse HTTP pour le téléchargement de fichier ---
            HttpHeaders headers = new HttpHeaders();
            // Indique que c'est un attachement (téléchargement) et propose un nom de fichier
            headers.setContentDispositionFormData("attachment", "annotations_" + dataset.getNomDataset().replaceAll("\\s+", "_").toLowerCase() + ".csv");
            // Indique le type de contenu (CSV)
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            // Indique la taille du contenu
            headers.setContentLength(csvContent.length);

            // Retourner la réponse avec le contenu CSV
            return new ResponseEntity<>(csvContent, headers, HttpStatus.OK);

        } catch (IllegalArgumentException e) {
            // Si le dataset n'est pas trouvé
            // On ne peut pas utiliser RedirectAttributes ici car ce n'est pas une redirection de page,
            // mais une réponse de fichier. Gérer l'erreur d'une autre manière, par exemple retourner un statut 404.
            System.err.println("Erreur lors de l'export CSV: " + e.getMessage());
            return new ResponseEntity<>(e.getMessage().getBytes(StandardCharsets.UTF_8), HttpStatus.NOT_FOUND); // Retourne 404 avec message d'erreur
        } catch (Exception e) {
            // Catcher d'autres erreurs potentielles (génération CSV, etc.)
            System.err.println("Erreur interne lors de l'export CSV: " + e.getMessage());
            return new ResponseEntity<>(e.getMessage().getBytes(StandardCharsets.UTF_8), HttpStatus.INTERNAL_SERVER_ERROR); // Retourne 500 avec message d'erreur
        }
    }

    // --- NOUVELLE METHODE : Supprimer (logiquement) un dataset (UC3-2) ---
    // Utilise POST pour changer l'état de la ressource
    @PostMapping("/datasets/{id}/delete") // URL POST pour la suppression (logique ou physique)
    public String deleteDataset(@PathVariable("id") Long datasetId, RedirectAttributes redirectAttributes) {
        try {
            System.out.println("Traitement de la requête de suppression pour le dataset ID: " + datasetId);
            Dataset dataset = datasetService.toggleDatasetStatus(datasetId); // Appelle le service pour inverser le statut
            String status = dataset.isEnabled() ? "réactivé" : "désactivé (supprimé logiquement)";
            redirectAttributes.addFlashAttribute("successMessage", "Dataset '" + dataset.getNomDataset() + "' a été " + status + ".");
            System.out.println("Dataset " + dataset.getNomDataset() + " a été " + status);

            // Rediriger vers le tableau de bord (où seuls les actifs sont listés)
            return "redirect:/admin/dashboard";

        } catch (IllegalArgumentException e) {
            // Si le dataset n'est pas trouvé
            System.err.println("Erreur lors de la suppression du dataset: " + e.getMessage());
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur lors de la suppression du dataset: " + e.getMessage());
            return "redirect:/admin/dashboard";
        } catch (Exception e) {
            // Attraper toute autre exception inattendue
            System.err.println("Exception inattendue lors de la suppression du dataset: " + e.getMessage());
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("errorMessage", "Erreur inattendue: " + e.getMessage());
            return "redirect:/admin/dashboard";
        }
    }


}