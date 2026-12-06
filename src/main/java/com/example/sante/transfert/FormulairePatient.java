package com.example.sante.transfert;

import com.example.sante.modele.Patient;

/**
 * Objet unique passe au controleur : MonFramework remplit ses champs a partir
 * des parametres de la requete qui portent le meme nom.
 * Les champs restent des types simples (int/String) : c'est la limite du framework.
 */
public class FormulairePatient {

    private int id;
    private String nom;
    private String prenom;
    private String dateNaissance;
    private String sexe;
    private String adresse;
    private String telephone;

    public static FormulairePatient depuis(Patient patient) {
        FormulairePatient formulaire = new FormulairePatient();
        formulaire.id = patient.getId();
        formulaire.nom = patient.getNom();
        formulaire.prenom = patient.getPrenom();
        formulaire.dateNaissance = patient.getDateNaissance();
        formulaire.sexe = patient.getSexe();
        formulaire.adresse = patient.getAdresse();
        formulaire.telephone = patient.getTelephone();
        return formulaire;
    }

    /** Applique les donnees sur une entite existante sans toucher a son uuid. */
    public void appliquerA(Patient patient) {
        patient.setNom(nom == null ? "" : nom.trim());
        patient.setPrenom(prenom == null ? "" : prenom.trim());
        patient.setDateNaissance(dateNaissance == null ? "" : dateNaissance.trim());
        patient.setSexe(sexe == null ? "" : sexe.trim());
        patient.setAdresse(adresse == null ? "" : adresse.trim());
        patient.setTelephone(telephone == null ? "" : telephone.trim());
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(String dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getSexe() {
        return sexe;
    }

    public void setSexe(String sexe) {
        this.sexe = sexe;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
}
