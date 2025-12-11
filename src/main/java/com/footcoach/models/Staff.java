package com.footcoach.models;

/**
 * Classe représentant un membre du Staff dans le système
 * Hérite de Personne
 */
public class Staff extends Personne {
    
    private String idStaff;
    private String role; // Médecin, Kinésithérapeute, Analyste, etc.
    private String specialite;
    
    // ========== CONSTRUCTEURS ==========
    
    public Staff() {
        super();
    }
    
    public Staff(String idStaff, String nom, String prenom, String email,
                 String telephone, String motDePasse, String role, String specialite) {
        super(null, nom, prenom, email, telephone, motDePasse, "STAFF");
        this.idStaff = idStaff;
        this.role = role;
        this.specialite = specialite;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    @Override
    public boolean authentifier(String motDePasse) {
        return this.getMotDePasse() != null && this.getMotDePasse().equals(motDePasse);
    }
    
    @Override
    public void afficherProfil() {
        System.out.println("=== Profil Staff ===");
        System.out.println("Nom: " + this.getNomComplet());
        System.out.println("Email: " + this.getEmail());
        System.out.println("Rôle: " + role);
        System.out.println("Spécialité: " + specialite);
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
    
    public String getIdStaff() {
        return idStaff;
    }
    
    public void setIdStaff(String idStaff) {
        this.idStaff = idStaff;
    }
    
    public String getRoleStaff() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getSpecialite() {
        return specialite;
    }
    
    public void setSpecialite(String specialite) {
        this.specialite = specialite;
    }
    
    @Override
    public String toString() {
        return "Staff{" +
                "idStaff='" + idStaff + '\'' +
                ", nom='" + this.getNom() + '\'' +
                ", role='" + role + '\'' +
                ", specialite='" + specialite + '\'' +
                '}';
    }
}