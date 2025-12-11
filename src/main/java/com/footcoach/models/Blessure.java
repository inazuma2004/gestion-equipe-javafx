package com.footcoach.models;

import java.time.LocalDate;

/**
 * Classe représentant une Blessure d'un Joueur dans le système
 */
public class Blessure {
    
    private String idBlessure;
    private Joueur joueur;
    private String type; // Musculaire, Articulaire, Traumatique, Autre
    private String zone; // Genou, Cheville, Épaule, Dos, etc.
    private LocalDate dateDebut;
    private LocalDate dateRetourEstimee;
    private LocalDate dateRetourReel;
    private String statut; // Actuelle, Guérie, Chronicisée
    private String description;
    private String medecin;
    private int gravite; // 1-5 (1: léger, 5: grave)
    
    // ========== CONSTRUCTEURS ==========
    
    public Blessure() {
        this.dateDebut = LocalDate.now();
        this.statut = "Actuelle";
    }
    
    public Blessure(String idBlessure, Joueur joueur, String type, String zone, 
                   LocalDate dateRetourEstimee, String description) {
        this();
        this.idBlessure = idBlessure;
        this.joueur = joueur;
        this.type = type;
        this.zone = zone;
        this.dateRetourEstimee = dateRetourEstimee;
        this.description = description;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public void enregistrerBlessure() {
        if (joueur != null) {
            joueur.enregistrerBlessure();
        }
        this.statut = "Actuelle";
        System.out.println("Blessure enregistrée pour " + joueur.getNomComplet());
    }
    
    public void actualisarBlessure(String newDescription, LocalDate newDateRetour, int newGravite) {
        this.description = newDescription;
        this.dateRetourEstimee = newDateRetour;
        this.gravite = newGravite;
        System.out.println("Blessure actualisée");
    }
    
    public void notifierRetour() {
        if (joueur != null && dateRetourReel != null) {
            joueur.retourDisponible();
            this.statut = "Guérie";
            System.out.println("Retour confirmé: " + joueur.getNomComplet() + " est disponible");
        }
    }
    
    public void enregistrerRetour(LocalDate dateRetour) {
        this.dateRetourReel = dateRetour;
        notifierRetour();
    }
    
    public int getJoursRestants() {
        if (dateRetourEstimee != null) {
            return (int) java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.now(), dateRetourEstimee);
        }
        return -1;
    }
    
    public boolean isEnCours() {
        return "Actuelle".equals(statut);
    }
    
    public void afficherDetailsBlesse() {
        System.out.println("=== Détails Blessure ===");
        if (joueur != null) {
            System.out.println("Joueur: " + joueur.getNomComplet());
        }
        System.out.println("Type: " + type);
        System.out.println("Zone: " + zone);
        System.out.println("Date début: " + dateDebut);
        System.out.println("Retour estimé: " + dateRetourEstimee);
        System.out.println("Gravité: " + gravite + "/5");
        System.out.println("Statut: " + statut);
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public String getIdBlessure() {
        return idBlessure;
    }
    
    public void setIdBlessure(String idBlessure) {
        this.idBlessure = idBlessure;
    }
    
    public Joueur getJoueur() {
        return joueur;
    }
    
    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getZone() {
        return zone;
    }
    
    public void setZone(String zone) {
        this.zone = zone;
    }
    
    public LocalDate getDateDebut() {
        return dateDebut;
    }
    
    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }
    
    public LocalDate getDateRetourEstimee() {
        return dateRetourEstimee;
    }
    
    public void setDateRetourEstimee(LocalDate dateRetourEstimee) {
        this.dateRetourEstimee = dateRetourEstimee;
    }
    
    public LocalDate getDateRetourReel() {
        return dateRetourReel;
    }
    
    public void setDateRetourReel(LocalDate dateRetourReel) {
        this.dateRetourReel = dateRetourReel;
    }
    
    public String getStatut() {
        return statut;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getMedecin() {
        return medecin;
    }
    
    public void setMedecin(String medecin) {
        this.medecin = medecin;
    }
    
    public int getGravite() {
        return gravite;
    }
    
    public void setGravite(int gravite) {
        this.gravite = Math.max(1, Math.min(5, gravite));
    }
    
    @Override
    public String toString() {
        return "Blessure{" +
                "idBlessure='" + idBlessure + '\'' +
                ", joueur=" + (joueur != null ? joueur.getNomComplet() : "null") +
                ", type='" + type + '\'' +
                ", zone='" + zone + '\'' +
                ", statut='" + statut + '\'' +
                '}';
    }
}