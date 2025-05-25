package com.monprojet.annotationplatform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller // Indique à Spring que c'est un contrôleur web
public class HomeController {

    @GetMapping("/") // Mappe les requêtes GET sur l'URL racine ("/") à cette méthode
    public String home(Model model) {
        model.addAttribute("message", "Bienvenue sur la plateforme d'annotation !");
        return "index"; // Retourne le nom de la vue (le fichier index.html dans templates)
    }
}
