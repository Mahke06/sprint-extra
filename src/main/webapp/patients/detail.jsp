<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.example.sante.modele.Patient, com.example.sante.util.Html" %>
<%
    Patient patient = (Patient) request.getAttribute("patient");
    boolean estMedecin = "MEDECIN".equals(session.getAttribute("role"));
    String racine = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Detail patient - Sante</title>
    <style><%@ include file="/css.jspf" %></style>
</head>
<body>
<div class="conteneur">
    <h1>Detail du patient</h1>
    <dl>
        <dt>Identifiant unique</dt><dd class="uuid"><%= Html.e(patient.getUuid()) %></dd>
        <dt>Nom</dt><dd><%= Html.e(patient.getNom()) %></dd>
        <dt>Prenom</dt><dd><%= Html.e(patient.getPrenom()) %></dd>
        <dt>Date de naissance</dt><dd><%= Html.e(patient.getDateNaissance()) %></dd>
        <dt>Sexe</dt><dd><%= Html.e(patient.getSexe()) %></dd>
        <dt>Adresse</dt><dd><%= Html.e(patient.getAdresse()) %></dd>
        <dt>Telephone</dt><dd><%= Html.e(patient.getTelephone()) %></dd>
    </dl>
    <div class="ligne-actions">
        <% if (estMedecin) { %>
        <a class="bouton" href="<%= racine %>/patients/formulaire?id=<%= patient.getId() %>">Modifier</a>
        <% } %>
        <a class="bouton secondaires" href="<%= racine %>/patients/liste">Retour a la liste</a>
    </div>
</div>
</body>
</html>
