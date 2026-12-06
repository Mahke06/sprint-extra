package com.example.sante.depot;

import com.example.sante.modele.Patient;
import com.example.sante.util.BaseDonnees;
import framework.annotation.AccesDonnees;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** Acces aux donnees patients en JDBC (le framework n'impose pas JPA). */
@AccesDonnees
public class DepotPatient {

    public DepotPatient() {
        try {
            BaseDonnees.initialiser();
        } catch (SQLException e) {
            throw new IllegalStateException("Initialisation de la base impossible", e);
        }
    }

    public List<Patient> lister() {
        List<Patient> patients = new ArrayList<>();
        try (Connection connexion = BaseDonnees.connexion();
             Statement instruction = connexion.createStatement();
             ResultSet resultats = instruction.executeQuery(
                     "SELECT id, uuid, nom, prenom, date_naissance, sexe, adresse, telephone "
                             + "FROM patients ORDER BY id")) {
            while (resultats.next()) {
                patients.add(lire(resultats));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture des patients impossible", e);
        }
        return patients;
    }

    public Patient trouver(int id) {
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "SELECT id, uuid, nom, prenom, date_naissance, sexe, adresse, telephone "
                             + "FROM patients WHERE id = ?")) {
            instruction.setInt(1, id);
            try (ResultSet resultats = instruction.executeQuery()) {
                return resultats.next() ? lire(resultats) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Lecture du patient impossible", e);
        }
    }

    public void creer(Patient patient) {
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "INSERT INTO patients (uuid, nom, prenom, date_naissance, sexe, adresse, telephone) "
                             + "VALUES (?, ?, ?, ?, ?, ?, ?)", Statement.RETURN_GENERATED_KEYS)) {
            ecrire(instruction, patient);
            instruction.executeUpdate();
            try (ResultSet cles = instruction.getGeneratedKeys()) {
                if (cles.next()) {
                    patient.setId(cles.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Creation du patient impossible", e);
        }
    }

    public void modifier(Patient patient) {
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "UPDATE patients SET nom = ?, prenom = ?, date_naissance = ?, sexe = ?, "
                             + "adresse = ?, telephone = ? WHERE id = ?")) {
            instruction.setString(1, patient.getNom());
            instruction.setString(2, patient.getPrenom());
            instruction.setString(3, patient.getDateNaissance());
            instruction.setString(4, patient.getSexe());
            instruction.setString(5, patient.getAdresse());
            instruction.setString(6, patient.getTelephone());
            instruction.setInt(7, patient.getId());
            instruction.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Modification du patient impossible", e);
        }
    }

    public void supprimer(int id) {
        try (Connection connexion = BaseDonnees.connexion();
             PreparedStatement instruction = connexion.prepareStatement(
                     "DELETE FROM patients WHERE id = ?")) {
            instruction.setInt(1, id);
            instruction.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Suppression du patient impossible", e);
        }
    }

    private static void ecrire(PreparedStatement instruction, Patient patient) throws SQLException {
        instruction.setString(1, patient.getUuid());
        instruction.setString(2, patient.getNom());
        instruction.setString(3, patient.getPrenom());
        instruction.setString(4, patient.getDateNaissance());
        instruction.setString(5, patient.getSexe());
        instruction.setString(6, patient.getAdresse());
        instruction.setString(7, patient.getTelephone());
    }

    private static Patient lire(ResultSet resultats) throws SQLException {
        Patient patient = new Patient();
        patient.setId(resultats.getInt("id"));
        patient.setUuid(resultats.getString("uuid"));
        patient.setNom(resultats.getString("nom"));
        patient.setPrenom(resultats.getString("prenom"));
        patient.setDateNaissance(resultats.getString("date_naissance"));
        patient.setSexe(resultats.getString("sexe"));
        patient.setAdresse(resultats.getString("adresse"));
        patient.setTelephone(resultats.getString("telephone"));
        return patient;
    }
}
