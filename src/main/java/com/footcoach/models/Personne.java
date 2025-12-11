package com.footcoach.models;

import java.time.LocalDate;

/**
 * Classe abstraite représentant une personne dans le système
 * Classe parente pour Coach et Staff
 */
public abstract class Personne {
    
    private String idPersonne;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDate dateCreation;
    private String motDePasse;
    private String role; // COACH ou STAFF
    
    // ========== CONSTRUCTEURS ==========
    
    public Personne() {
        this.dateCreation = LocalDate.now();
    }
    
    public Personne(String idPersonne, String nom, String prenom, String email, 
                    String telephone, String motDePasse, String role) {
        this.idPersonne = idPersonne;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.motDePasse = motDePasse;
        this.role = role;
        this.dateCreation = LocalDate.now();
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public abstract boolean authentifier(String motDePasse);
    
    public abstract void afficherProfil();
    
    public String getNomComplet() {
        return nom + " " + prenom;
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public String getIdPersonne() {
        return idPersonne;
    }
    
    public void setIdPersonne(String idPersonne) {
        this.idPersonne = idPersonne;
    }
    
    public String getNom() {
        return nom;
    }
    
    public void setNom(String nom) {
        this.nom = nom;
    }
    
    public String getPrenom() {
        return prenom;
    }
    
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getTelephone() {
        return telephone;
    }
    
    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }
    
    public LocalDate getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDate dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public String getMotDePasse() {
        return motDePasse;
    }
    
    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return "Personne{" +
                "idPersonne='" + idPersonne + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}