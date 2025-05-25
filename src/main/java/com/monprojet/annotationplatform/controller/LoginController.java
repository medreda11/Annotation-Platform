package com.monprojet.annotationplatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {

    @GetMapping("/login") // Mappe les requêtes GET sur /login à cette méthode
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {
        // Si le paramètre 'error' est présent dans l'URL (ex: /login?error),
        // cela signifie que la connexion a échoué.
        if (error != null) {
            model.addAttribute("errorMessage", "Login ou mot de passe invalide.");
        }
        // Si le paramètre 'logout' est présent (ex: /login?logout),
        // cela signifie que l'utilisateur s'est déconnecté.
        if (logout != null) {
            model.addAttribute("logoutMessage", "Vous avez été déconnecté avec succès.");
        }
        return "login"; // Retourne le nom de la vue (le fichier login.html dans templates)
    }
}