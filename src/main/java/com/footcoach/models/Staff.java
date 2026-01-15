package com.footcoach.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un membre du Staff dans le système
 * Hérite de Personne
 * Alignée avec les tables personne + staff de la base de données
 */
public class Staff extends Personne {
    
    private int idStaff;  // FK vers personne.id_personne
    private String role;  // Médecin, Kinésithérapeute, Analyste, etc.
    
    // ========== CONSTRUCTEURS ==========
    
    public Staff() {
        super();
    }
    
    public Staff(String nom, String prenom, String email, String telephone) {
        super(nom, prenom, email, telephone, "staff");
    }
    
    public Staff(String nom, String prenom, String email, String telephone, String role) {
        super(nom, prenom, email, telephone, "staff");
        this.role = role;
    }
    
    public Staff(int idStaff, String nom, String prenom, String email,
                 String telephone, String role, LocalDateTime dateCreation) {
        super(idStaff, nom, prenom, email, telephone, "staff", dateCreation);
        this.idStaff = idStaff;
        this.role = role;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    @Override
    public boolean authentifier(String motDePasse) {
        // À adapter selon votre système d'authentification
        return true;
    }
    
    @Override
    public void afficherProfil() {
        System.out.println("=== Profil Staff ===");
        System.out.println("ID: " + this.getIdPersonne());
        System.out.println("Nom: " + this.getNomComplet());
        System.out.println("Email: " + this.getEmail());
        System.out.println("Téléphone: " + this.getTelephone());
        System.out.println("Rôle: " + role);
        System.out.println("Date création: " + this.getDateCreation());
    }
    
    public void consulterStats() {
        System.out.println("Staff " + this.getNomComplet() + " consulte les statistiques");
    }
    
    public void genererRapport() {
        System.out.println("Staff " + this.getNomComplet() + " génère un rapport");
    }
    
    public void suivreBlessures() {
        System.out.println("Staff " + this.getNomComplet() + " suit les blessures des joueurs");
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public int getIdStaff() {
        return idStaff;
    }
    
    public void setIdStaff(int idStaff) {
        this.idStaff = idStaff;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    @Override
    public String toString() {
        return "Staff{" +
                "idStaff=" + idStaff +
                ", nom='" + this.getNom() + '\'' +
                ", prenom='" + this.getPrenom() + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}