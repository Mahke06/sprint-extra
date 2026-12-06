<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.example.sante.modele.Patient, com.example.sante.util.Html, java.util.List" %>
<%
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    boolean estMedecin = "MEDECIN".equals(session.getAttribute("role"));
    String erreur = (String) request.getAttribute("erreur");
    String racine = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Patients - Sante</title>
    <style><%@ include file="/css.jspf" %></style>
</head>
<body>
<div class="conteneur">
    <div class="ligne-actions">
        <h1 style="margin: 0 auto 0 0">Liste des patients</h1>
        <% if (estMedecin) { %>
        <a class="bouton" href="<%= racine %>/patients/nouveau">Nouveau patient</a>
        <% } %>
        <a class="bouton secondaires" href="<%= racine %>/deconnexion">Deconnexion</a>
    </div>

    <% if (erreur != null) { %>
    <p class="erreur"><%= Html.e(erreur) %></p>
    <% } %>

    <% if (patients == null || patients.isEmpty()) { %>
    <p class="vide">Aucun patient enregistre.</p>
    <% } else { %>
    <table>
        <thead>
        <tr>
            <th>Identifiant unique</th>
            <th>Nom</th>
            <th>Prenom</th>
            <th>Date de naissance</th>
            <th>Sexe</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <% for (Patient patient : patients) { %>
        <tr>
            <td class="uuid"><%= Html.e(patient.getUuid()) %></td>
            <td><a href="<%= racine %>/patients/detail?id=<%= patient.getId() %>"><%= Html.e(patient.getNom()) %></a></td>
            <td><%= Html.e(patient.getPrenom()) %></td>
            <td><%= Html.e(patient.getDateNaissance()) %></td>
            <td><%= Html.e(patient.getSexe()) %></td>
            <td>
                <a href="<%= racine %>/patients/detail?id=<%= patient.getId() %>">Detail</a>
                <% if (estMedecin) { %>
                | <a href="<%= racine %>/patients/formulaire?id=<%= patient.getId() %>">Modifier</a>
                <form method="post" action="<%= racine %>/patients/supprimer" style="display:inline">
                    <input type="hidden" name="id" value="<%= patient.getId() %>">
                    <button class="danger" type="submit">Supprimer</button>
                </form>
                <% } %>
            </td>
        </tr>
        <% } %>
        </tbody>
    </table>
    <% } %>
</div>
</body>
</html>
