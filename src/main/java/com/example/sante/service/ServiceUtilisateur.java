package com.example.sante.service;

import com.example.sante.depot.DepotUtilisateur;
import com.example.sante.modele.Utilisateur;
import com.example.sante.transfert.FormulaireConnexion;
import com.example.sante.util.MotDePasse;
import framework.annotation.Injecter;
import framework.annotation.ServiceMetier;

/** Authentification : un objet de formulaire en entree, un utilisateur ou null. */
@ServiceMetier
public class ServiceUtilisateur {

    @Injecter
    private DepotUtilisateur depot;

    public Utilisateur authentifier(FormulaireConnexion formulaire) {
        Utilisateur utilisateur = depot.trouverParLogin(formulaire.getIdentifiant());
        if (utilisateur == null) {
            return null;
        }
        return MotDePasse.verifier(formulaire.getMotDePasse(), utilisateur.getMotDePasse())
                ? utilisateur : null;
    }
}
