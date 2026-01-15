package com.footcoach.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un Coach dans le système
 * Hérite de Personne
 * Alignée avec les tables personne + coach de la base de données
 */
public class Coach extends Personne {
    
    private int idCoach;  // FK vers personne.id_personne
    private int experience; // Nombre d'années d'expérience
    private String licence; // Numéro de licence d'entraîneur
    
    // ========== CONSTRUCTEURS ==========
    
    public Coach() {
        super();
    }
    
    public Coach(String nom, String prenom, String email, String telephone) {
        super(nom, prenom, email, telephone, "coach");
    }
    
    public Coach(String nom, String prenom, String email, String telephone,
                 int experience, String licence) {
        super(nom, prenom, email, telephone, "coach");
        this.experience = experience;
        this.licence = licence;
    }
    
    public Coach(int idCoach, String nom, String prenom, String email,
                 String telephone, int experience, String licence, LocalDateTime dateCreation) {
        super(idCoach, nom, prenom, email, telephone, "coach", dateCreation);
        this.idCoach = idCoach;
        this.experience = experience;
        this.licence = licence;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    @Override
    public boolean authentifier(String motDePasse) {
        // À adapter selon votre système d'authentification
        return true;
    }
    
    @Override
    public void afficherProfil() {
        System.out.println("=== Profil Coach ===");
        System.out.println("ID: " + this.getIdPersonne());
        System.out.println("Nom: " + this.getNomComplet());
        System.out.println("Email: " + this.getEmail());
        System.out.println("Téléphone: " + this.getTelephone());
        System.out.println("Expérience: " + experience + " ans");
        System.out.println("Licence: " + licence);
        System.out.println("Date création: " + this.getDateCreation());
    }
    
    public void creerJoueur(Joueur joueur) {
        System.out.println("Coach " + this.getNomComplet() + " a créé le joueur: " + joueur.getNomComplet());
    }
    
    public void modifierJoueur(Joueur joueur) {
        System.out.println("Coach " + this.getNomComplet() + " a modifié le joueur: " + joueur.getNomComplet());
    }
    
    public void planifierEntrainement(Entrainement entrainement) {
        System.out.println("Coach " + this.getNomComplet() + " a planifié un entraînement");
    }
    
    public void enregistrerMatch(Match match) {
        System.out.println("Coach " + this.getNomComplet() + " a enregistré un match");
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public int getIdCoach() {
        return idCoach;
    }
    
    public void setIdCoach(int idCoach) {
        this.idCoach = idCoach;
    }
    
    public int getExperience() {
        return experience;
    }
    
    public void setExperience(int experience) {
        this.experience = experience;
    }
    
    public String getLicence() {
        return licence;
    }
    
    public void setLicence(String licence) {
        this.licence = licence;
    }
    
    @Override
    public String toString() {
        return "Coach{" +
                "idCoach=" + idCoach +
                ", nom='" + this.getNom() + '\'' +
                ", prenom='" + this.getPrenom() + '\'' +
                ", experience=" + experience +
                ", licence='" + licence + '\'' +
                '}';
    }
}