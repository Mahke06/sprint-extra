package com.example.sante.modele;

/** Utilisateur authentifie, conserve dans la session sous le cle "utilisateur". */
public class Utilisateur {

    private int id;
    private String login;
    private String motDePasse;
    private Role role;

    public Utilisateur() {
    }

    public Utilisateur(String login, String motDePasse, Role role) {
        this.login = login;
        this.motDePasse = motDePasse;
        this.role = role;
    }

    public boolean estMedecin() {
        return role == Role.MEDECIN;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
