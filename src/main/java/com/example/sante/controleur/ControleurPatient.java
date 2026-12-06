package com.example.sante.controleur;

import com.example.sante.modele.Patient;
import com.example.sante.service.ServicePatient;
import com.example.sante.transfert.FormulairePatient;
import com.example.sante.transfert.ResultatEnregistrement;
import com.example.sante.util.Redirection;
import framework.annotation.Auth;
import framework.annotation.Controller;
import framework.annotation.Injecter;
import framework.annotation.UrlMapping;
import framework.modelview.ModelAndView;

@Controller
public class ControleurPatient {

    @Injecter
    private ServicePatient service;

    @Auth
    @UrlMapping("/patients/liste")
    public ModelAndView liste() {
        ModelAndView vue = new ModelAndView("/patients/liste.jsp");
        vue.ajouterValeur("patients", service.lister());
        return vue;
    }

    @Auth
    @UrlMapping("/patients/detail")
    public ModelAndView detail(int id) {
        Patient patient = service.trouver(id);
        if (patient == null) {
            ModelAndView vue = liste();
            vue.ajouterValeur("erreur", "Patient introuvable");
            return vue;
        }
        ModelAndView vue = new ModelAndView("/patients/detail.jsp");
        vue.ajouterValeur("patient", patient);
        return vue;
    }

    @Auth(roles = {"MEDECIN"})
    @UrlMapping("/patients/nouveau")
    public ModelAndView nouveau() {
        ModelAndView vue = new ModelAndView("/patients/formulaire.jsp");
        vue.ajouterValeur("formulaire", new FormulairePatient());
        return vue;
    }

    @Auth(roles = {"MEDECIN"})
    @UrlMapping("/patients/formulaire")
    public ModelAndView formulaire(int id) {
        Patient patient = service.trouver(id);
        if (patient == null) {
            ModelAndView vue = liste();
            vue.ajouterValeur("erreur", "Patient introuvable");
            return vue;
        }
        ModelAndView vue = new ModelAndView("/patients/formulaire.jsp");
        vue.ajouterValeur("formulaire", FormulairePatient.depuis(patient));
        return vue;
    }

    @Auth(roles = {"MEDECIN"})
    @UrlMapping(value = "/patients/enregistrer", method = "POST")
    public ModelAndView enregistrer(FormulairePatient formulaire) {
        ResultatEnregistrement resultat = service.enregistrer(formulaire);
        if (!resultat.reussi()) {
            ModelAndView vue = new ModelAndView("/patients/formulaire.jsp");
            vue.ajouterValeur("formulaire", formulaire);
            vue.ajouterValeur("erreurs", resultat.erreurs());
            return vue;
        }
        return Redirection.vers("/patients/liste");
    }

    @Auth(roles = {"MEDECIN"})
    @UrlMapping(value = "/patients/supprimer", method = "POST")
    public ModelAndView supprimer(int id) {
        service.supprimer(id);
        return Redirection.vers("/patients/liste");
    }
}
