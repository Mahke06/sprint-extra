<%@ page contentType="text/html; charset=UTF-8" %>
<%
    String cible = (String) request.getAttribute("cible");
    if (cible == null) {
        cible = "/";
    }
    response.sendRedirect(request.getContextPath() + cible);
%>
