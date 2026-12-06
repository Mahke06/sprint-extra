<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.example.sante.transfert.FormulairePatient, com.example.sante.util.Html, java.util.List" %>
<%
    FormulairePatient formulaire = (FormulairePatient) request.getAttribute("formulaire");
    List<String> erreurs = (List<String>) request.getAttribute("erreurs");
    String racine = request.getContextPath();
    boolean modification = formulaire.getId() > 0;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title><%= modification ? "Modifier" : "Nouveau" %> patient - Sante</title>
    <style><%@ include file="/css.jspf" %></style>
</head>
<body>
<div class="conteneur">
    <h1><%= modification ? "Modifier le patient" : "Nouveau patient" %></h1>

    <% if (erreurs != null && !erreurs.isEmpty()) { %>
    <ul class="erreurs">
        <% for (String erreur : erreurs) { %>
        <li><%= Html.e(erreur) %></li>
        <% } %>
    </ul>
    <% } %>

    <form method="post" action="<%= racine %>/patients/enregistrer">
        <input type="hidden" name="id" value="<%= formulaire.getId() %>">

        <label for="nom">Nom</label>
        <input id="nom" name="nom" value="<%= Html.e(formulaire.getNom()) %>" required>

        <label for="prenom">Prenom</label>
        <input id="prenom" name="prenom" value="<%= Html.e(formulaire.getPrenom()) %>" required>

        <label for="dateNaissance">Date de naissance (AAAA-MM-JJ)</label>
        <input id="dateNaissance" name="dateNaissance" value="<%= Html.e(formulaire.getDateNaissance()) %>" required>

        <label for="sexe">Sexe</label>
        <select id="sexe" name="sexe">
            <option value="">Non renseigne</option>
            <option value="Homme" <%= "Homme".equals(formulaire.getSexe()) ? "selected" : "" %>>Homme</option>
            <option value="Femme" <%= "Femme".equals(formulaire.getSexe()) ? "selected" : "" %>>Femme</option>
        </select>

        <label for="adresse">Adresse</label>
        <input id="adresse" name="adresse" value="<%= Html.e(formulaire.getAdresse()) %>">

        <label for="telephone">Telephone</label>
        <input id="telephone" name="telephone" value="<%= Html.e(formulaire.getTelephone()) %>">

        <div class="ligne-actions">
            <button type="submit">Enregistrer</button>
            <a class="bouton secondaires" href="<%= racine %>/patients/liste">Annuler</a>
        </div>
    </form>
</div>
</body>
</html>
