package com.monprojet.annotationplatform.service;

import com.monprojet.annotationplatform.model.Role;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    List<Role> getAllRoles();
    Optional<Role> getRoleById(Long id); // Utile pour la création/modification d'utilisateur
    Role findRoleByName(String name); // Utile pour l'initializer ou autres logiques par nom
}