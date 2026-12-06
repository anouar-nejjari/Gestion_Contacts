package com.isga.contacts;

public class Contact {
    private long id;
    private String nom;
    private String prenom;
    private String telephone;

    public Contact(long id, String nom, String prenom, String telephone) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
    }

    public long getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getTelephone() { return telephone; }

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
