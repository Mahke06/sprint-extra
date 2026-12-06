package com.example.sante.service;

import com.example.sante.depot.DepotPatient;
import com.example.sante.modele.Patient;
import com.example.sante.transfert.FormulairePatient;
import com.example.sante.transfert.ResultatEnregistrement;
import framework.annotation.Injecter;
import framework.annotation.ServiceMetier;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Logique metier du CRUD : une seule objet en entree, un seul resultat en sortie. */
@ServiceMetier
public class ServicePatient {

    @Injecter
    private DepotPatient depot;

    public List<Patient> lister() {
        return depot.lister();
    }

    public Patient trouver(int id) {
        return depot.trouver(id);
    }

    public ResultatEnregistrement enregistrer(FormulairePatient formulaire) {
        List<String> erreurs = valider(formulaire);
        if (!erreurs.isEmpty()) {
            return ResultatEnregistrement.echec(erreurs);
        }

        boolean creation = formulaire.getId() <= 0;
        Patient patient = creation ? new Patient() : depot.trouver(formulaire.getId());
        if (patient == null) {
            return ResultatEnregistrement.echec(List.of("Patient introuvable"));
        }
        if (creation) {
            patient.setUuid(UUID.randomUUID().toString());
        }

        formulaire.appliquerA(patient);
        if (creation) {
            depot.creer(patient);
        } else {
            depot.modifier(patient);
        }
        return ResultatEnregistrement.succes();
    }

    public void supprimer(int id) {
        if (id > 0) {
            depot.supprimer(id);
        }
    }

    private static List<String> valider(FormulairePatient formulaire) {
        List<String> erreurs = new ArrayList<>();
        if (formulaire.getNom() == null || formulaire.getNom().isBlank()) {
            erreurs.add("Le nom est obligatoire");
        }
        if (formulaire.getPrenom() == null || formulaire.getPrenom().isBlank()) {
            erreurs.add("Le prenom est obligatoire");
        }
        if (formulaire.getDateNaissance() == null || formulaire.getDateNaissance().isBlank()) {
            erreurs.add("La date de naissance est obligatoire");
        } else {
            try {
                LocalDate.parse(formulaire.getDateNaissance().trim());
            } catch (DateTimeParseException e) {
                erreurs.add("La date de naissance doit etre au format AAAA-MM-JJ");
            }
        }
        return erreurs;
    }
}
