<%@ page contentType="text/html; charset=UTF-8" %>
<%@ page import="com.example.sante.util.Html" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Connexion - Sante</title>
    <style><%@ include file="/css.jspf" %></style>
</head>
<body>
<div class="conteneur">
    <h1>Connexion</h1>
    <%
        String erreur = (String) request.getAttribute("erreur");
        if (erreur != null) {
    %>
    <p class="erreur"><%= Html.e(erreur) %></p>
    <% } %>
    <form method="post" action="${pageContext.request.contextPath}/connexion">
        <label for="identifiant">Identifiant</label>
        <input id="identifiant" name="identifiant" required>

        <label for="motDePasse">Mot de passe</label>
        <input id="motDePasse" name="motDePasse" type="password" required>

        <div class="ligne-actions">
            <button type="submit">Se connecter</button>
        </div>
    </form>
    <p class="vide">Comptes de demonstration : medecin1 / medecin123 et patient1 / patient123</p>
</div>
</body>
</html>
