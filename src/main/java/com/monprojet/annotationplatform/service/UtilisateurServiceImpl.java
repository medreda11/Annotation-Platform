package com.monprojet.annotationplatform.service;

import com.monprojet.annotationplatform.model.Role;
import com.monprojet.annotationplatform.model.Utilisateur;
import com.monprojet.annotationplatform.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UtilisateurServiceImpl(UtilisateurRepository utilisateurRepository, RoleService roleService, PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    // --- ADMIN Methods ---
    @Override
    @Transactional(readOnly = true)
    public List<Utilisateur> getAllEnabledUsers() {
        return utilisateurRepository.findAllByEnabled(true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Utilisateur> getUserById(Long id) {
        return utilisateurRepository.findById(id);
    }

    @Override
    public Utilisateur createUser(String nom, String prenom, String login, Long roleId) {
        if (utilisateurRepository.findByLogin(login).isPresent()) {
            throw new IllegalArgumentException("Le login '" + login + "' est déjà utilisé.");
        }
        Role role = roleService.getRoleById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Rôle non trouvé avec l'ID: " + roleId));
        String rawPassword = UUID.randomUUID().toString().substring(0, 8);
        String encodedPassword = passwordEncoder.encode(rawPassword);
        Utilisateur nouvelUtilisateur = new Utilisateur(nom, prenom, login, encodedPassword, role, true);
        Utilisateur savedUser = utilisateurRepository.save(nouvelUtilisateur);
        System.out.println("DEBUG: Mot de passe généré pour l'utilisateur '" + login + "': " + rawPassword);
        return savedUser;
    }

    @Override
    public Utilisateur updateUser(Long id, String nom, String prenom, String login, Long roleId) throws UsernameNotFoundException, IllegalArgumentException {
        Utilisateur existingUser = utilisateurRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'ID: " + id));

        Optional<Utilisateur> userWithSameLogin = utilisateurRepository.findByLogin(login);
        if (userWithSameLogin.isPresent() && !userWithSameLogin.get().getId().equals(id)) {
            throw new IllegalArgumentException("Le login '" + login + "' est déjà utilisé par un autre utilisateur.");
        }
        Role newRole = roleService.getRoleById(roleId)
                .orElseThrow(() -> new IllegalArgumentException("Rôle non trouvé avec l'ID: " + roleId));
        existingUser.setNom(nom);
        existingUser.setPrenom(prenom);
        existingUser.setLogin(login);
        existingUser.setRole(newRole);
        return utilisateurRepository.save(existingUser);
    }

    @Override
    public Utilisateur toggleUserStatus(Long id) throws UsernameNotFoundException {
        Utilisateur existingUser = utilisateurRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur non trouvé avec l'ID: " + id));
        existingUser.setEnabled(!existingUser.isEnabled());
        return utilisateurRepository.save(existingUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Utilisateur> getAllActiveAnnotators() {
        Role annotatorRole = roleService.findRoleByName("ANNOTATOR");
        if (annotatorRole == null) {
            System.err.println("ATTENTION : Le rôle 'ANNOTATOR' n'existe pas en base de données ! Impossible de récupérer les annotateurs.");
            return List.of();
        }
        return utilisateurRepository.findByRoleAndEnabled(annotatorRole, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Utilisateur> findUserByLogin(String login) {
        return utilisateurRepository.findByLogin(login); // Utilise la méthode existante dans le repository
    }
}