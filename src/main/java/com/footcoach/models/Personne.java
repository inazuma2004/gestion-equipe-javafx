package com.footcoach.models;

import java.time.LocalDateTime;

/**
 * Classe abstraite représentant une personne dans le système
 * Classe parente pour Coach et Staff
 * Alignée avec la table personne de la base de données
 */
public abstract class Personne {
    
    private int idPersonne;  // Correspond à id_personne (AUTO_INCREMENT)
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private LocalDateTime dateCreation;
    private String typePersonne; // ENUM: 'coach', 'staff' ou 'admin'
    private String username; // username pour authentification
    private String passwordHash; // hash du mot de passe (password_hash)
    private boolean actif = true; // actif/inactif
    
    // ========== CONSTRUCTEURS ==========
    
    public Personne() {
        this.dateCreation = LocalDateTime.now();
    }
    
    public Personne(String nom, String prenom, String email, 
                    String telephone, String typePersonne) {
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.typePersonne = typePersonne;
        this.dateCreation = LocalDateTime.now();
    }
    
    public Personne(int idPersonne, String nom, String prenom, String email, 
                    String telephone, String typePersonne, LocalDateTime dateCreation) {
        this.idPersonne = idPersonne;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.telephone = telephone;
        this.typePersonne = typePersonne;
        this.dateCreation = dateCreation;
    }

    // Optional setters for authentication fields
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public abstract boolean authentifier(String motDePasse);
    
    public abstract void afficherProfil();
    
    public String getNomComplet() {
        return nom + " " + prenom;
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public int getIdPersonne() {
        return idPersonne;
    }
    
    public void setIdPersonne(int idPersonne) {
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
    
    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
    
    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
    
    public String getTypePersonne() {
        return typePersonne;
    }
    
    public void setTypePersonne(String typePersonne) {
        this.typePersonne = typePersonne;
    }

    // Compatibility helper: role string for legacy code
    public String getRole() {
        return typePersonne != null ? typePersonne.toUpperCase() : null;
    }
    
    @Override
    public String toString() {
        return "Personne{" +
                "idPersonne=" + idPersonne +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", email='" + email + '\'' +
                ", typePersonne='" + typePersonne + '\'' +
                '}';
    }
}