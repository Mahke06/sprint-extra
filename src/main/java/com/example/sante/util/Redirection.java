package com.example.sante.util;

import framework.modelview.ModelAndView;

/**
 * Le framework ne sait pas faire de redirect : on lui fournit une JSP
 * intermediaire qui appelle response.sendRedirect().
 */
public final class Redirection {

    private Redirection() {
    }

    public static ModelAndView vers(String cible) {
        ModelAndView vue = new ModelAndView("/redirection.jsp");
        vue.ajouterValeur("cible", cible);
        return vue;
    }
}
