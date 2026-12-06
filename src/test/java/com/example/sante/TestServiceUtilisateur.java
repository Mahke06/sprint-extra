package com.example.sante;

import com.example.sante.depot.DepotUtilisateur;
import com.example.sante.modele.Role;
import com.example.sante.service.ServiceUtilisateur;
import com.example.sante.transfert.FormulaireConnexion;
import java.lang.reflect.Field;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TestServiceUtilisateur {

    private ServiceUtilisateur service;

    @BeforeAll
    static void baseEnMemoire() {
        System.setProperty("sante.jdbc.url", "jdbc:h2:mem:test-service-utilisateur;DB_CLOSE_DELAY=-1");
    }

    @BeforeEach
    void preparer() throws Exception {
        service = new ServiceUtilisateur();
        Field champ = ServiceUtilisateur.class.getDeclaredField("depot");
        champ.setAccessible(true);
        champ.set(service, new DepotUtilisateur());
    }

    private static FormulaireConnexion connexion(String identifiant, String motDePasse) {
        FormulaireConnexion formulaire = new FormulaireConnexion();
        formulaire.setIdentifiant(identifiant);
        formulaire.setMotDePasse(motDePasse);
        return formulaire;
    }

    @Test
    void bonMotDePasseAuthentifieLeMedecin() {
        var utilisateur = service.authentifier(connexion("medecin1", "medecin123"));
        assertNotNull(utilisateur);
        assertEquals(Role.MEDECIN, utilisateur.getRole());
        assertTrue(utilisateur.estMedecin());
    }

    @Test
    void bonMotDePasseAuthentifieLePatient() {
        var utilisateur = service.authentifier(connexion("patient1", "patient123"));
        assertNotNull(utilisateur);
        assertEquals(Role.PATIENT, utilisateur.getRole());
        assertFalse(utilisateur.estMedecin());
    }

    @Test
    void mauvaisIdentifiantOuMotDePasseEstRefuse() {
        assertNull(service.authentifier(connexion("medecin1", "mauvais")));
        assertNull(service.authentifier(connexion("inconnu", "medecin123")));
    }
}
