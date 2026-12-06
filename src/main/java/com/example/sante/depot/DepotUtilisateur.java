package com.example.sante.depot;

import com.example.sante.modele.Role;
import com.example.sante.modele.Utilisateur;
import com.example.sante.util.BaseDonnees;
import com.example.sante.util.MotDePasse;
import framework.annotation.AccesDonnees;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Acces aux comptes et creation des comptes de demonstration. */
@AccesDonnees
public class DepotUtilisateur {

    public DepotUtilisateur() {
        try {
            BaseDonnees.initialiser();
            creerComptesInitiaux();
        } catch (SQLException e) {
            throw new IllegalStateException("Initialisation des utilisateurs impossible", e);
        }
    }

    public Utilisateur trouverParLogin(String login) {
        if (login == null) {
            return null;
        }
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "SELECT id, login, mot_de_passe, role FROM utilisateurs WHERE login = ?")) {
            instruction.setString(1, login);
            try (ResultSet resultats = instruction.executeQuery()) {
                if (!resultats.next()) {
                    return null;
                }
                Utilisateur utilisateur = new Utilisateur();
                utilisateur.setId(resultats.getInt("id"));
                utilisateur.setLogin(resultats.getString("login"));
                utilisateur.setMotDePasse(resultats.getString("mot_de_passe"));
                utilisateur.setRole(Role.valueOf(resultats.getString("role")));
                return utilisateur;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture de l'utilisateur impossible", e);
        }
    }

    private static void creerComptesInitiaux() throws SQLException {
        try (Connection connexion = BaseDonnees.connexion();
             Statement instruction = connexion.createStatement();
             ResultSet resultats = instruction.executeQuery("SELECT COUNT(*) FROM utilisateurs")) {
            resultats.next();
            if (resultats.getInt(1) > 0) {
                return;
            }
        }
        ajouter("medecin1", "medecin123", Role.MEDECIN);
        ajouter("patient1", "patient123", Role.PATIENT);
    }

    private static void ajouter(String login, String motDePasse, Role role) throws SQLException {
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "INSERT INTO utilisateurs (login, mot_de_passe, role) VALUES (?, ?, ?)")) {
            instruction.setString(1, login);
            instruction.setString(2, MotDePasse.hasher(motDePasse));
            instruction.setString(3, role.name());
            instruction.executeUpdate();
        }
    }
}
