package com.footcoach.models;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un Match dans le système
 */
public class Match {
    
    private String idMatch;
    private LocalDate date;
    private LocalTime heure;
    private String adversaire;
    private int scoreEquipe;
    private int scoreAdversaire;
    private String statut; // Prévu, En cours, Terminé
    private String lieu;
    private Coach coach;
    private List<Joueur> composition; // Liste des joueurs sélectionnés
    
    // ========== CONSTRUCTEURS ==========
    
    public Match() {
        this.scoreEquipe = 0;
        this.scoreAdversaire = 0;
        this.statut = "Prévu";
        this.composition = new ArrayList<>();
    }
    
    public Match(String idMatch, LocalDate date, LocalTime heure, String adversaire, String lieu) {
        this();
        this.idMatch = idMatch;
        this.date = date;
        this.heure = heure;
        this.adversaire = adversaire;
        this.lieu = lieu;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public void enregistrerResultat(int scoreEquipe, int scoreAdversaire) {
        this.scoreEquipe = scoreEquipe;
        this.scoreAdversaire = scoreAdversaire;
        this.statut = "Terminé";
        
        System.out.println("Résultat enregistré: " + scoreEquipe + " - " + scoreAdversaire);
    }
    
    public void analyserMatch() {
        System.out.println("=== Analyse du Match ===");
        System.out.println("Adversaire: " + adversaire);
        System.out.println("Date: " + date + " à " + heure);
        System.out.println("Résultat: " + scoreEquipe + " - " + scoreAdversaire);
        System.out.println("Statut: " + statut);
    }
    
    public List<Joueur> obtenirComposition() {
        return composition;
    }
    
    public void ajouterJoueurComposition(Joueur joueur) {
        if (!composition.contains(joueur)) {
            composition.add(joueur);
        }
    }
    
    public void retirerJoueurComposition(Joueur joueur) {
        composition.remove(joueur);
    }
    
    public boolean isTermine() {
        return "Terminé".equals(statut);
    }
    
    public boolean isPrevu() {
        return "Prévu".equals(statut);
    }
    
    public String getResultat() {
        if ("Terminé".equals(statut)) {
            return scoreEquipe + " - " + scoreAdversaire;
        }
        return "Non joué";
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public String getIdMatch() {
        return idMatch;
    }
    
    public void setIdMatch(String idMatch) {
        this.idMatch = idMatch;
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
    
    public String getAdversaire() {
        return adversaire;
    }
    
    public void setAdversaire(String adversaire) {
        this.adversaire = adversaire;
    }
    
    public int getScoreEquipe() {
        return scoreEquipe;
    }
    
    public void setScoreEquipe(int scoreEquipe) {
        this.scoreEquipe = scoreEquipe;
    }
    
    public int getScoreAdversaire() {
        return scoreAdversaire;
    }
    
    public void setScoreAdversaire(int scoreAdversaire) {
        this.scoreAdversaire = scoreAdversaire;
    }
    
    public String getStatut() {
        return statut;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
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
    
    public void setComposition(List<Joueur> composition) {
        this.composition = composition;
    }
    
    @Override
    public String toString() {
        return "Match{" +
                "idMatch='" + idMatch + '\'' +
                ", date=" + date +
                ", adversaire='" + adversaire + '\'' +
                ", resultat=" + getResultat() +
                ", statut='" + statut + '\'' +
                '}';
    }
}