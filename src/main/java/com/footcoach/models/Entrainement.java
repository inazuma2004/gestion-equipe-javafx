package com.footcoach.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant une séance d'Entraînement dans le système
 */
public class Entrainement {
    
    private String idEntrainement;
    private LocalDate date;
    private LocalTime heure;
    private String type; // Technique, Tactique, Physique, Récupération
    private int duree; // En minutes
    private String lieu;
    private Coach coach;
    private List<Joueur> participants;
    private String description;
    private String statut; // Planifié, Effectué, Annulé
    
    // ========== CONSTRUCTEURS ==========
    
    public Entrainement() {
        this.participants = new ArrayList<>();
        this.statut = "Planifié";
    }
    
    public Entrainement(String idEntrainement, LocalDate date, LocalTime heure,
                       String type, int duree, String lieu) {
        this();
        this.idEntrainement = idEntrainement;
        this.date = date;
        this.heure = heure;
        this.type = type;
        this.duree = duree;
        this.lieu = lieu;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public void planifier() {
        this.statut = "Planifié";
        System.out.println("Entraînement planifié le " + date + " à " + heure);
    }
    
    public void marquerPresence(Joueur joueur) {
        if (!participants.contains(joueur)) {
            participants.add(joueur);
            System.out.println(joueur.getNomComplet() + " présent à l'entraînement");
        }
    }
    
    public void marquerAbsence(Joueur joueur) {
        participants.remove(joueur);
        System.out.println(joueur.getNomComplet() + " absent de l'entraînement");
    }
    
    public void validerEntrainement() {
        this.statut = "Effectué";
        System.out.println("Entraînement validé. Participants: " + participants.size());
    }
    
    public void annulerEntrainement() {
        this.statut = "Annulé";
    }
    
    public int getParticipiants() {
        return participants.size();
    }
    
    public double getTauxPresence(int totalJoueurs) {
        if (totalJoueurs == 0) return 0;
        return (double) participants.size() / totalJoueurs * 100;
    }
    
    public void afficherDetailsEntrainement() {
        System.out.println("=== Détails Entraînement ===");
        System.out.println("Type: " + type);
        System.out.println("Date: " + date + " à " + heure);
        System.out.println("Durée: " + duree + " minutes");
        System.out.println("Lieu: " + lieu);
        System.out.println("Participants: " + participants.size());
        System.out.println("Statut: " + statut);
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public String getIdEntrainement() {
        return idEntrainement;
    }
    
    public void setIdEntrainement(String idEntrainement) {
        this.idEntrainement = idEntrainement;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public LocalTime getHeure() {
        return heure;
    }
    
    public void setHeure(LocalTime heure) {
        this.heure = heure;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public int getDuree() {
        return duree;
    }
    
    public void setDuree(int duree) {
        this.duree = duree;
    }
    
    public String getLieu() {
        return lieu;
    }
    
    public void setLieu(String lieu) {
        this.lieu = lieu;
    }
    
    public Coach getCoach() {
        return coach;
    }
    
    public void setCoach(Coach coach) {
        this.coach = coach;
    }
    
    public List<Joueur> getParticipants() {
        return participants;
    }
    
    public void setParticipants(List<Joueur> participants) {
        this.participants = participants;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getStatut() {
        return statut;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    @Override
    public String toString() {
        return "Entrainement{" +
                "idEntrainement='" + idEntrainement + '\'' +
                ", date=" + date +
                ", type='" + type + '\'' +
                ", duree=" + duree +
                ", participants=" + participants.size() +
                ", statut='" + statut + '\'' +
                '}';
    }
}