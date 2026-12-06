package com.example.sante;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Demarre un vrai Tomcat avec la WAR explosee et teste le CRUD en HTTP. */
class TestServeurHttp {

    private static Tomcat tomcat;
    private static String base;

    @BeforeAll
    static void demarrerServeur() throws Exception {
        System.setProperty("sante.jdbc.url", "jdbc:h2:mem:test-http;DB_CLOSE_DELAY=-1");

        Path cible = Path.of("target/webapp-test");
        copier(Path.of("src/main/webapp"), cible);
        copier(Path.of("target/classes"), cible.resolve("WEB-INF/classes"));

        tomcat = new Tomcat();
        tomcat.setBaseDir(Files.createTempDirectory("tomcat-sante").toString());
        tomcat.setPort(0);
        tomcat.getConnector();
        Context contexte = tomcat.addWebapp("", cible.toAbsolutePath().toString());
        contexte.setReloadable(false);
        tomcat.start();
        base = "http://localhost:" + tomcat.getConnector().getLocalPort();
    }

    @AfterAll
    static void arreterServeur() throws Exception {
        if (tomcat != null) {
            tomcat.stop();
            tomcat.destroy();
        }
    }

    private static void copier(Path source, Path cible) throws Exception {
        Files.createDirectories(cible);
        try (Stream<Path> fichiers = Files.walk(source)) {
            for (Path fichier : fichiers.toList()) {
                Path destination = cible.resolve(source.relativize(fichier));
                if (Files.isDirectory(fichier)) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(fichier, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            }
        }
    }

    @Test
    void racineRedirigeVersLaConnexion() {
        ClientHttp client = new ClientHttp();
        HttpResponse<String> reponse = client.get("/");
        assertEquals(302, reponse.statusCode());
        assertEquals("/connexion", reponse.headers().firstValue("Location").orElse(null));
        HttpResponse<String> page = client.get("/connexion");
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("<h1>Connexion</h1>"));
    }

    @Test
    void listePatientsNecessiteUneSession() {
        HttpResponse<String> reponse = new ClientHttp().get("/patients/liste");
        assertEquals(401, reponse.statusCode());
    }

    @Test
    void parcoursCrudCompletMedecin() {
        ClientHttp client = new ClientHttp();

        HttpResponse<String> mauvaisLogin = client.post("/connexion",
                "identifiant=medecin1&motDePasse=mauvais");
        assertEquals(200, mauvaisLogin.statusCode());
        assertTrue(mauvaisLogin.body().contains("incorrect"));

        HttpResponse<String> login = client.post("/connexion",
                "identifiant=medecin1&motDePasse=medecin123");
        assertEquals(302, login.statusCode());
        assertEquals("/patients/liste", login.headers().firstValue("Location").orElse(null));

        HttpResponse<String> liste = client.get("/patients/liste");
        assertEquals(200, liste.statusCode());
        assertTrue(liste.body().contains("Liste des patients"));

        HttpResponse<String> creation = client.post("/patients/enregistrer",
                "id=0&nom=Rakoto&prenom=Andry&dateNaissance=1990-05-12&sexe=Homme");
        assertEquals(302, creation.statusCode());

        String apresCreation = client.get("/patients/liste").body();
        assertTrue(apresCreation.contains("Rakoto"));
        String uuidInitial = extraireUuid(apresCreation);
        assertNotNull(uuidInitial, "L'identifiant unique doit etre affiche");
        int id = extraireId(apresCreation);

        HttpResponse<String> invalide = client.post("/patients/enregistrer",
                "id=" + id + "&nom=&prenom=Test&dateNaissance=2000-01-01");
        assertEquals(200, invalide.statusCode());
        assertTrue(invalide.body().contains("Le nom est obligatoire"));

        HttpResponse<String> modification = client.post("/patients/enregistrer",
                "id=" + id + "&nom=Rabe&prenom=Andry&dateNaissance=1990-05-12&sexe=Homme");
        assertEquals(302, modification.statusCode());

        String apresModification = client.get("/patients/liste").body();
        assertTrue(apresModification.contains("Rabe"));
        assertEquals(uuidInitial, extraireUuid(apresModification), "L'UUID ne doit pas changer");

        HttpResponse<String> suppression = client.post("/patients/supprimer", "id=" + id);
        assertEquals(302, suppression.statusCode());
        assertFalse(client.get("/patients/liste").body().contains("Rabe"));
    }

    @Test
    void patientPeutLireMaisPasEcrire() {
        ClientHttp client = new ClientHttp();
        HttpResponse<String> connexionPatient = client.post("/connexion",
                "identifiant=patient1&motDePasse=patient123");
        assertEquals(302, connexionPatient.statusCode());

        HttpResponse<String> liste = client.get("/patients/liste");
        assertEquals(200, liste.statusCode());
        assertFalse(liste.body().contains("Nouveau patient"));
        assertFalse(liste.body().contains("Supprimer"));

        assertEquals(403, client.post("/patients/enregistrer",
                "id=0&nom=Interdit&prenom=Patient&dateNaissance=2000-01-01").statusCode());
        assertEquals(403, client.get("/patients/nouveau").statusCode());
    }

    private static String extraireUuid(String html) {
        Matcher moteur = Pattern.compile("[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}")
                .matcher(html);
        return moteur.find() ? moteur.group() : null;
    }

    private static int extraireId(String html) {
        Matcher moteur = Pattern.compile("/patients/detail\\?id=(\\d+)").matcher(html);
        assertTrue(moteur.find(), "Lien de detail absent");
        return Integer.parseInt(moteur.group(1));
    }

    /** Petit client HTTP avec gestion du cookie de session. */
    private static final class ClientHttp {
        private final HttpClient http = HttpClient.newHttpClient();
        private String cookie;

        HttpResponse<String> get(String chemin) {
            return envoyer("GET", chemin, null);
        }

        HttpResponse<String> post(String chemin, String parametres) {
            return envoyer("POST", chemin, parametres);
        }

        private HttpResponse<String> envoyer(String methode, String chemin, String corps) {
            HttpRequest.Builder requete = HttpRequest.newBuilder(URI.create(base + chemin));
            if (cookie != null) {
                requete.header("Cookie", cookie);
            }
            if ("POST".equals(methode)) {
                requete.header("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8")
                        .POST(HttpRequest.BodyPublishers.ofString(corps == null ? "" : corps,
                                StandardCharsets.UTF_8));
            } else {
                requete.GET();
            }
            try {
                HttpResponse<String> reponse = http.send(requete.build(),
                        HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
                List<String> cookies = reponse.headers().allValues("Set-Cookie");
                if (!cookies.isEmpty()) {
                    cookie = cookies.get(0).split(";", 2)[0];
                }
                return reponse;
            } catch (Exception e) {
                throw new IllegalStateException("Requete HTTP impossible : " + chemin, e);
            }
        }
    }
}
