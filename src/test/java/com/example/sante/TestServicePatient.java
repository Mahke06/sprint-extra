package com.example.sante;

import com.example.sante.depot.DepotPatient;
import com.example.sante.modele.Patient;
import com.example.sante.service.ServicePatient;
import com.example.sante.transfert.FormulairePatient;
import com.example.sante.transfert.ResultatEnregistrement;
import framework.annotation.Injecter;
import java.lang.reflect.Field;
import java.util.List;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TestServicePatient {

    private ServicePatient service;

    @BeforeAll
    static void baseEnMemoire() {
        System.setProperty("sante.jdbc.url", "jdbc:h2:mem:test-service-patient;DB_CLOSE_DELAY=-1");
    }

    @BeforeEach
    void preparer() throws Exception {
        DepotPatient depot = new DepotPatient();
        try (var connexion = com.example.sante.util.BaseDonnees.connexion();
             var instruction = connexion.createStatement()) {
            instruction.executeUpdate("DELETE FROM patients");
        }
        service = new ServicePatient();
        Field champ = ServicePatient.class.getDeclaredField("depot");
        champ.setAccessible(true);
        champ.set(service, depot);
    }

    private static FormulairePatient formulaire(String nom, String prenom) {
        FormulairePatient formulaire = new FormulairePatient();
        formulaire.setNom(nom);
        formulaire.setPrenom(prenom);
        formulaire.setDateNaissance("1990-05-12");
        formulaire.setSexe("Homme");
        return formulaire;
    }

    @Test
    void creationGenereUnIdentifiantUnique() {
        ResultatEnregistrement resultat = service.enregistrer(formulaire("Rakoto", "Andry"));

        assertTrue(resultat.reussi());
        List<Patient> patients = service.lister();
        assertEquals(1, patients.size());
        assertNotNull(patients.get(0).getUuid());
        assertEquals(36, patients.get(0).getUuid().length());
        assertEquals("Rakoto", patients.get(0).getNom());
        assertTrue(patients.get(0).getId() > 0);
    }

    @Test
    void modificationConserveLIdentifiantUnique() {
        service.enregistrer(formulaire("Rakoto", "Andry"));
        Patient initial = service.lister().get(0);
        String uuidInitial = initial.getUuid();

        FormulairePatient modification = FormulairePatient.depuis(initial);
        modification.setNom("Rabe");
        assertTrue(service.enregistrer(modification).reussi());

        Patient modifie = service.trouver(initial.getId());
        assertEquals("Rabe", modifie.getNom());
        assertEquals(uuidInitial, modifie.getUuid());
        assertEquals(initial.getId(), modifie.getId());
    }

    @Test
    void validationRefuseLesChampsInvalides() {
        FormulairePatient invalide = formulaire("", "Andry");
        invalide.setDateNaissance("pas-une-date");

        ResultatEnregistrement resultat = service.enregistrer(invalide);

        assertFalse(resultat.reussi());
        assertTrue(resultat.erreurs().contains("Le nom est obligatoire"));
        assertTrue(resultat.erreurs().contains("La date de naissance doit etre au format AAAA-MM-JJ"));
        assertTrue(service.lister().isEmpty());
    }

    @Test
    void suppressionRetireLePatient() {
        service.enregistrer(formulaire("Rakoto", "Andry"));
        int id = service.lister().get(0).getId();

        service.supprimer(id);

        assertTrue(service.lister().isEmpty());
        assertNull(service.trouver(id));
    }

    @Test
    void injectionDuDepotEstBienPresente() throws Exception {
        Field champ = ServicePatient.class.getDeclaredField("depot");
        assertTrue(champ.isAnnotationPresent(Injecter.class));
    }
}
