package com.example.sante.util;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Acces JDBC H2. L'URL peut etre surchargee par la propriete "sante.jdbc.url". */
public final class BaseDonnees {

    private static final String URL_PAR_DEFAUT = "jdbc:h2:file:./data/sante";
    private static final String UTILISATEUR = "sa";
    private static final String MOT_DE_PASSE = "";

    static {
        // Enregistre explicitement le pilote : DriverManager peut deja avoir ete
        // initialise par un autre classloader (par exemple les tests JUnit).
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("Pilote H2 introuvable");
        }
    }

    private BaseDonnees() {
    }

    private static String url() {
        return System.getProperty("sante.jdbc.url", URL_PAR_DEFAUT);
    }

    public static Connection connexion() throws SQLException {
        String url = url();
        if (url.startsWith("jdbc:h2:file:")) {
            String chemin = url.substring("jdbc:h2:file:".length()).split(";", 2)[0];
            try {
                Path parent = Path.of(chemin).toAbsolutePath().getParent();
                if (parent != null) {
                    Files.createDirectories(parent);
                }
            } catch (Exception ignored) {
                // H2 sait aussi creer le repertoire ; on ne bloque pas sur ce cas.
            }
        }
        return DriverManager.getConnection(url, UTILISATEUR, MOT_DE_PASSE);
    }

    /** Cree le schema une seule fois, sans ecraser les donnees existantes. */
    public static void initialiser() throws SQLException {
        try (Connection connexion = connexion(); Statement instruction = connexion.createStatement()) {
            instruction.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS patients (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        uuid VARCHAR(36) NOT NULL UNIQUE,
                        nom VARCHAR(100) NOT NULL,
                        prenom VARCHAR(100) NOT NULL,
                        date_naissance VARCHAR(10) NOT NULL,
                        sexe VARCHAR(20),
                        adresse VARCHAR(255),
                        telephone VARCHAR(30)
                    )""");
            instruction.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS utilisateurs (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        login VARCHAR(100) NOT NULL UNIQUE,
                        mot_de_passe VARCHAR(255) NOT NULL,
                        role VARCHAR(20) NOT NULL
                    )""");
        }
    }
}
