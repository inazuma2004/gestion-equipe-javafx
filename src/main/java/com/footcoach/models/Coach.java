package com.footcoach.models;

/**
 * Classe représentant un Coach dans le système
 * Hérite de Personne
 */
public class Coach extends Personne {
    
    private String idCoach;
    private int experience; // Nombre d'années d'expérience
    private String licence; // Numéro de licence d'entraîneur
    
    // ========== CONSTRUCTEURS ==========
    
    public Coach() {
        super();
    }
    
    public Coach(String idCoach, String nom, String prenom, String email,
                 String telephone, String motDePasse, int experience, String licence) {
        super(null, nom, prenom, email, telephone, motDePasse, "COACH");
        this.idCoach = idCoach;
        this.experience = experience;
        this.licence = licence;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    @Override
    public boolean authentifier(String motDePasse) {
        return this.getMotDePasse() != null && this.getMotDePasse().equals(motDePasse);
    }
    
    @Override
    public void afficherProfil() {
        System.out.println("=== Profil Coach ===");
        System.out.println("Nom: " + this.getNomComplet());
        System.out.println("Email: " + this.getEmail());
        System.out.println("Expérience: " + experience + " ans");
        System.out.println("Licence: " + licence);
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
    
    public String getIdCoach() {
        return idCoach;
    }
    
    public void setIdCoach(String idCoach) {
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
                "idCoach='" + idCoach + '\'' +
                ", nom='" + this.getNom() + '\'' +
                ", experience=" + experience +
                ", licence='" + licence + '\'' +
                '}';
    }
}