package com.example.sante.transfert;

/** Objet unique pour les donnees de connexion. */
public class FormulaireConnexion {

    private String identifiant;
    private String motDePasse;

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
}
