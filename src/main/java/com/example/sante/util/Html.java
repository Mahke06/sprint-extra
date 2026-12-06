package com.example.sante.util;

/** Echappement minimal pour afficher des donnees saisies dans une JSP. */
public final class Html {

    private Html() {
    }

    public static String e(String valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
