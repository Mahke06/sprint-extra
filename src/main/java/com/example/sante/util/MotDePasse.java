package com.example.sante.util;

import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/** Hachage PBKDF2, sans dependance externe. */
public final class MotDePasse {

    private static final int ITERATIONS = 120_000;
    private static final int TAILLE_SEL = 16;
    private static final int TAILLE_HASH = 256;
    private static final SecureRandom HASARD = new SecureRandom();

    private MotDePasse() {
    }

    public static String hasher(String clair) {
        byte[] sel = new byte[TAILLE_SEL];
        HASARD.nextBytes(sel);
        byte[] hash = calculer(clair, sel, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(sel)
                + ":" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifier(String clair, String stocke) {
        if (clair == null || stocke == null) {
            return false;
        }
        String[] parties = stocke.split(":", 3);
        if (parties.length != 3) {
            return false;
        }
        try {
            int iterations = Integer.parseInt(parties[0]);
            byte[] sel = Base64.getDecoder().decode(parties[1]);
            byte[] attendu = Base64.getDecoder().decode(parties[2]);
            byte[] calcule = calculer(clair, sel, iterations);
            return java.security.MessageDigest.isEqual(attendu, calcule);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] calculer(String clair, byte[] sel, int iterations) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clair.toCharArray(), sel, iterations, TAILLE_HASH);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de hacher le mot de passe", e);
        }
    }
}
