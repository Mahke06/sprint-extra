package com.example.sante.transfert;

import java.util.List;

/** Resultat unique renvoye par le service : succes ou liste des erreurs. */
public record ResultatEnregistrement(boolean reussi, List<String> erreurs) {

    public static ResultatEnregistrement succes() {
        return new ResultatEnregistrement(true, List.of());
    }

    public static ResultatEnregistrement echec(List<String> erreurs) {
        return new ResultatEnregistrement(false, List.copyOf(erreurs));
    }
}
