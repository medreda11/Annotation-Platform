package com.monprojet.annotationplatform.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {

    @GetMapping("/accueil")
    public String handleAccueil(Authentication authentication) {
        if (authentication != null) {
            for (GrantedAuthority authority : authentication.getAuthorities()) {
                String roleName = authority.getAuthority();

                // Vérifier si l'utilisateur a le rôle ADMIN
                if ("ROLE_ADMIN".equals(roleName)) {
                    System.out.println("Utilisateur ADMIN connecté, redirection vers le tableau de bord Admin...");
                    return "redirect:/admin/dashboard"; // Rediriger vers le tableau de bord Admin
                }
                // Vérifier si l'utilisateur a le rôle ANNOTATOR
                if ("ROLE_ANNOTATOR".equals(roleName)) {
                    System.out.println("Utilisateur ANNOTATOR connecté, redirection vers la liste de ses datasets...");
                    return "redirect:/annotator/datasets"; // Rediriger vers la liste des datasets de l'annotateur (NOUVEAU)
                }
            }
            System.out.println("Utilisateur connecté sans rôle ADMIN/ANNOTATOR valide, redirection vers login...");
            return "redirect:/login";
        }
        System.out.println("Authentication object is null, redirection vers login...");
        return "redirect:/login";
    }
}