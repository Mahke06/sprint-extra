package com.example.sante.controleur;

import com.example.sante.modele.Utilisateur;
import com.example.sante.service.ServiceUtilisateur;
import com.example.sante.transfert.FormulaireConnexion;
import com.example.sante.util.Redirection;
import framework.annotation.Controller;
import framework.annotation.Injecter;
import framework.annotation.UrlMapping;
import framework.modelview.ModelAndView;
import framework.session.Session;

@Controller
public class ControleurConnexion {

    @Injecter
    private ServiceUtilisateur service;

    @UrlMapping("/")
    public ModelAndView accueil(Session session) {
        String destination = session.getAttribute("utilisateur") == null
                ? "/connexion" : "/patients/liste";
        return Redirection.vers(destination);
    }

    @UrlMapping("/connexion")
    public ModelAndView connexion() {
        return new ModelAndView("/connexion.jsp");
    }

    @UrlMapping(value = "/connexion", method = "POST")
    public ModelAndView connecter(FormulaireConnexion formulaire, Session session) {
        Utilisateur utilisateur = service.authentifier(formulaire);
        if (utilisateur == null) {
            ModelAndView vue = new ModelAndView("/connexion.jsp");
            vue.ajouterValeur("erreur", "Identifiant ou mot de passe incorrect");
            return vue;
        }
        session.setAttribute("utilisateur", utilisateur);
        // MonFramework2 lit ce attribut pour verifier @Auth(roles = ...)
        session.setAttribute("role", utilisateur.getRole().name());
        return Redirection.vers("/patients/liste");
    }

    @UrlMapping("/deconnexion")
    public ModelAndView deconnecter(Session session) {
        session.removeAttribute("utilisateur");
        session.removeAttribute("role");
        return Redirection.vers("/connexion");
    }
}
