package com.footcoach.models;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Classe représentant une Blessure
 * Alignée avec la table blessure de la base de données
 */
public class Blessure {

    private int idBles; // AUTO_INCREMENT (id_bles)
    private int idJoueur; // FK vers joueur.id_joueur
    private String type;
    private LocalDateTime dateRetour;
    private String statut; // active, guérie
    private int idStaff; // FK vers staff.id_staff
    private LocalDateTime dateCreation;

    // Variables non-BD (transients)
    private Joueur joueur;
    private Staff staff;

    // ========== CONSTRUCTEURS ==========

    public Blessure() {
        this.statut = "active";
        this.dateCreation = LocalDateTime.now();
    }

    public Blessure(int idJoueur, String type, LocalDateTime dateRetour) {
        this();
        this.idJoueur = idJoueur;
        this.type = type;
        this.dateRetour = dateRetour;
    }

    public Blessure(int idBles, int idJoueur, String type, LocalDateTime dateRetour,
            String statut, int idStaff, LocalDateTime dateCreation) {
        this.idBles = idBles;
        this.idJoueur = idJoueur;
        this.type = type;
        this.dateRetour = dateRetour;
        this.statut = statut;
        this.idStaff = idStaff;
        this.dateCreation = dateCreation;
    }

    // ========== MÉTHODES MÉTIER ==========

    public int getJoursRestants() {
        if (dateRetour != null && "active".equals(statut)) {
            return (int) ChronoUnit.DAYS.between(LocalDateTime.now(), dateRetour);
        }
        return 0;
    }

    public boolean isActive() {
        return "active".equals(statut);
    }

    public void guerir() {
        this.statut = "guérie";
        System.out.println("Blessure du joueur ID " + idJoueur + " guérie");
    }

    public void afficherDetails() {
        System.out.println("=== Blessure ===");
        System.out.println("ID: " + idBles);
        System.out.println("Joueur ID: " + idJoueur);
        System.out.println("Type: " + type);
        System.out.println("Date retour: " + dateRetour);
        System.out.println("Jours restants: " + getJoursRestants());
        System.out.println("Statut: " + statut);
    }

    // ========== GETTERS & SETTERS ==========

    public int getIdBles() {
        return idBles;
    }

    public void setIdBles(int idBles) {
        this.idBles = idBles;
    }

    public int getIdJoueur() {
        return idJoueur;
    }

    public void setIdJoueur(int idJoueur) {
        this.idJoueur = idJoueur;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDateTime getDateRetour() {
        return dateRetour;
    }

    public void setDateRetour(LocalDateTime dateRetour) {
        this.dateRetour = dateRetour;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdStaff() {
        return idStaff;
    }

    public void setIdStaff(int idStaff) {
        this.idStaff = idStaff;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Joueur getJoueur() {
        return joueur;
    }

    public void setJoueur(Joueur joueur) {
        this.joueur = joueur;
    }

    public Staff getStaff() {
        return staff;
    }

    public void setStaff(Staff staff) {
        this.staff = staff;
    }

    @Override
    public String toString() {
        return "Blessure{" +
                "idBles=" + idBles +
                ", idJoueur=" + idJoueur +
                ", type='" + type + '\'' +
                ", statut='" + statut + '\'' +
                ", dateRetour=" + dateRetour +
                '}';
    }
}
