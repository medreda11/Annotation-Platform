package com.monprojet.annotationplatform.service;

// ... autres imports ...
import com.monprojet.annotationplatform.model.Role;
import com.monprojet.annotationplatform.model.Utilisateur;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;
import java.util.Optional; // Importer Optional


public interface UtilisateurService {

    // Récupère tous les utilisateurs actifs (pour la liste admin par défaut)
    List<Utilisateur> getAllEnabledUsers();

    // Récupère un utilisateur par son ID (actif ou inactif)
    Optional<Utilisateur> getUserById(Long id);

    // Crée un nouvel utilisateur (principalement annotateur via UI)
    // Le mot de passe est généré et encodé ici.
    Utilisateur createUser(String nom, String prenom, String login, Long roleId);

    // Met à jour un utilisateur existant (nom, prenom, login, role). Ne change pas le mot de passe.
    Utilisateur updateUser(Long id, String nom, String prenom, String login, Long roleId) throws UsernameNotFoundException, IllegalArgumentException;

    // Active ou désactive logiquement un utilisateur
    Utilisateur toggleUserStatus(Long id) throws UsernameNotFoundException;

    // Récupère tous les utilisateurs actifs ayant le rôle ANNOTATOR
    List<Utilisateur> getAllActiveAnnotators();

    // Méthode pour trouver un utilisateur par son login
    Optional<Utilisateur> findUserByLogin(String login); // Nouvelle méthode
}