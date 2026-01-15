package com.footcoach.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe représentant un Match de football
 * Alignée avec la table match_foot de la base de données
 */
public class Match {

    private int idMatch; // AUTO_INCREMENT
    private LocalDateTime date;
    private String adversaire;
    private int scoreEquipe;
    private int scoreAdversaire;
    private String statut; // planifié, en_cours, terminé
    private int idCoach; // FK vers coach.id_coach
    private LocalDateTime dateCreation;

    // Variables non-BD (transients)
    private Coach coach;
    private List<Joueur> composition;

    // ========== CONSTRUCTEURS ==========

    public Match() {
        this.scoreEquipe = 0;
        this.scoreAdversaire = 0;
        this.statut = "planifié";
        this.composition = new ArrayList<>();
        this.dateCreation = LocalDateTime.now();
    }

    public Match(LocalDateTime date, String adversaire, int idCoach) {
        this();
        this.date = date;
        this.adversaire = adversaire;
        this.idCoach = idCoach;
    }

    public Match(int idMatch, LocalDateTime date, String adversaire, int scoreEquipe,
            int scoreAdversaire, String statut, int idCoach, LocalDateTime dateCreation) {
        this.idMatch = idMatch;
        this.date = date;
        this.adversaire = adversaire;
        this.scoreEquipe = scoreEquipe;
        this.scoreAdversaire = scoreAdversaire;
        this.statut = statut;
        this.idCoach = idCoach;
        this.dateCreation = dateCreation;
        this.composition = new ArrayList<>();
    }

    // ========== MÉTHODES MÉTIER ==========

    public void demarrer() {
        this.statut = "en_cours";
        System.out.println("Match contre " + adversaire + " démarré");
    }

    public void terminer() {
        this.statut = "terminé";
        System.out.println("Match terminé: " + scoreEquipe + " - " + scoreAdversaire);
    }

    public void ajouterJoueur(Joueur joueur) {
        if (!composition.contains(joueur)) {
            composition.add(joueur);
        }
    }

    public void enregistrerBut(Joueur joueur) {
        this.scoreEquipe++;
        joueur.setButs(joueur.getButs() + 1);
        System.out.println("But marqué par " + joueur.getNomComplet());
    }

    public void enregistrerButAdversaire() {
        this.scoreAdversaire++;
    }

    public int getDifference() {
        return scoreEquipe - scoreAdversaire;
    }

    public void afficherDetails() {
        System.out.println("=== Match ===");
        System.out.println("ID: " + idMatch);
        System.out.println("Date: " + date);
        System.out.println("Adversaire: " + adversaire);
        System.out.println("Score: " + scoreEquipe + " - " + scoreAdversaire);
        System.out.println("Statut: " + statut);
        System.out.println("Composition: " + composition.size() + " joueurs");
    }

    public String getResultat() {
        return this.scoreEquipe + " - " + this.scoreAdversaire;
    }

    // ========== GETTERS & SETTERS ==========

    public int getIdMatch() {
        return idMatch;
    }

    public void setIdMatch(int idMatch) {
        this.idMatch = idMatch;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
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

    public int getIdCoach() {
        return idCoach;
    }

    public void setIdCoach(int idCoach) {
        this.idCoach = idCoach;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Coach getCoach() {
        return coach;
    }

    public void setCoach(Coach coach) {
        this.coach = coach;
    }

    public List<Joueur> getComposition() {
        return composition;
    }

    public void setComposition(List<Joueur> composition) {
        this.composition = composition;
    }

    @Override
    public String toString() {
        return "Match{" +
                "idMatch=" + idMatch +
                ", date=" + date +
                ", adversaire='" + adversaire + '\'' +
                ", score=" + scoreEquipe + "-" + scoreAdversaire +
                ", statut='" + statut + '\'' +
                '}';
    }
}
