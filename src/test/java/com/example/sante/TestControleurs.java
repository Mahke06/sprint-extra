package com.example.sante;

import com.example.sante.controleur.ControleurConnexion;
import com.example.sante.controleur.ControleurPatient;
import framework.annotation.Auth;
import framework.annotation.Controller;
import framework.annotation.UrlMapping;
import framework.session.Session;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Verifie que les controleurs respectent les regles du framework et la regle "peu de parametres". */
class TestControleurs {

    @Test
    void controleursAnnotesEtRoutesUniques() {
        verifier(ControleurPatient.class);
        verifier(ControleurConnexion.class);

        Set<String> routes = new HashSet<>();
        for (Class<?> classe : new Class<?>[]{ControleurPatient.class, ControleurConnexion.class}) {
            for (Method methode : classe.getDeclaredMethods()) {
                UrlMapping mapping = methode.getAnnotation(UrlMapping.class);
                if (mapping != null) {
                    assertTrue(routes.add(mapping.method() + " " + mapping.value()),
                            "Route dupliquee : " + mapping.value());
                }
            }
        }
    }

    @Test
    void routesPatientProtegeesParAuth() {
        for (Method methode : ControleurPatient.class.getDeclaredMethods()) {
            if (methode.isAnnotationPresent(UrlMapping.class)) {
                assertTrue(methode.isAnnotationPresent(Auth.class),
                        methode.getName() + " doit etre protege");
            }
        }
    }

    @Test
    void ecrituresReserveesAuMedecinParLeFramework() {
        Set<String> ecritures = Set.of("/patients/nouveau", "/patients/formulaire",
                "/patients/enregistrer", "/patients/supprimer");
        for (Method methode : ControleurPatient.class.getDeclaredMethods()) {
            UrlMapping mapping = methode.getAnnotation(UrlMapping.class);
            if (mapping == null) {
                continue;
            }
            Auth auth = methode.getAnnotation(Auth.class);
            if (ecritures.contains(mapping.value())) {
                assertArrayEquals(new String[]{"MEDECIN"}, auth.roles(),
                        methode.getName() + " doit exiger le role MEDECIN");
            } else {
                assertEquals(0, auth.roles().length,
                        methode.getName() + " est une lecture : tous les connectes y ont acces");
            }
        }
    }

    @Test
    void typesDeParametresCompatiblesAvecMonFramework() {
        for (Class<?> classe : new Class<?>[]{ControleurPatient.class, ControleurConnexion.class}) {
            for (Method methode : classe.getDeclaredMethods()) {
                for (Parameter parametre : methode.getParameters()) {
                    Class<?> type = parametre.getType();
                    boolean acceptable = type == String.class || type == int.class || type == double.class
                            || type == boolean.class || type == Session.class
                            || type.getPackageName().equals("com.example.sante.transfert");
                    assertTrue(acceptable, type.getName() + " n'est pas injectable par MonFramework");
                }
            }
        }
    }

    private static void verifier(Class<?> classe) {
        assertTrue(classe.isAnnotationPresent(Controller.class), classe.getSimpleName() + " doit etre @Controller");
        int maxParametres = 0;
        for (Method methode : classe.getDeclaredMethods()) {
            if (methode.isAnnotationPresent(UrlMapping.class)) {
                maxParametres = Math.max(maxParametres, methode.getParameterCount());
            }
        }
        assertTrue(maxParametres <= 2, "Trop de parametres dans " + classe.getSimpleName());
    }
}
