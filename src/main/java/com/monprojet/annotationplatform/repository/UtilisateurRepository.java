package com.monprojet.annotationplatform.repository;

import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.model.Role; // Importer Role

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByLogin(String login); // Ajoutée si manquante
    Optional<Utilisateur> findByLoginAndEnabled(String login, boolean enabled); // Ajoutée
    List<Utilisateur> findAllByEnabled(boolean enabled); // Ajoutée
    List<Utilisateur> findByRoleAndEnabled(Role role, boolean enabled); // Ajoutée
}