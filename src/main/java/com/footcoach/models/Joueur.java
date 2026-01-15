package com.footcoach.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un Joueur dans le système
 * Alignée avec la table joueur de la base de données
 */
public class Joueur {

    private int idJoueur; // AUTO_INCREMENT
    private String nom;
    private String prenom;
    private int age;
    private String poste; // Gardien, Défenseur, Milieu, Attaquant
    private int numero;
    private int buts;
    private int passes;
    private int cartons;
    private int minutesJouees;
    private double forme; // Forme actuelle (0-10)
    private LocalDateTime dateCreation;
    private int cleanSheets;
    private int saves;

    // ========== CONSTRUCTEURS ==========

    public Joueur() {
        this.forme = 7.5;
        this.buts = 0;
        this.passes = 0;
        this.cartons = 0;
        this.minutesJouees = 0;
        this.cleanSheets = 0;
        this.saves = 0;
        this.dateCreation = LocalDateTime.now();
    }

    public Joueur(String nom, String prenom, int age,
            String poste, int numero) {
        this();
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.poste = poste;
        this.numero = numero;
    }

    public Joueur(int idJoueur, String nom, String prenom, int age,
            String poste, int numero, int buts, int passes, int cartons,
            int minutesJouees, double forme, LocalDateTime dateCreation,
            int cleanSheets, int saves, String statut) {
        this.idJoueur = idJoueur;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.poste = poste;
        this.numero = numero;
        this.buts = buts;
        this.passes = passes;
        this.cartons = cartons;
        this.minutesJouees = minutesJouees;
        this.forme = forme;
        this.dateCreation = dateCreation;
        this.cleanSheets = cleanSheets;
        this.saves = saves;
        this.statut = statut;
    }

    // ========== MÉTHODES MÉTIER ==========

    public double calculForme() {
        // Estimation des matchs joués (90 min par match)
        int matchsJoues = Math.max(1, minutesJouees / 90);
        double nouvelleForme = 6.0; // Base form

        if ("Gardien".equalsIgnoreCase(poste)) {
            // Formule Gardien: Clean Sheets, Saves per match
            double savePerMatch = (double) saves / matchsJoues;
            double cleanSheetBonus = (double) cleanSheets / matchsJoues * 2.0; // Bonus significatif pour CS

            nouvelleForme += (savePerMatch * 0.5) + cleanSheetBonus;

            // Penalité pour buts encaissés non tracés explicitement ici mais implicitement
            // via manque de CS?
            // On se base sur saves et clean sheets.
        } else {
            // Formule joueur de champ
            double butsPerMatch = (double) buts / matchsJoues;
            double passesPerMatch = (double) passes / matchsJoues;

            if ("Attaquant".equalsIgnoreCase(poste)) {
                nouvelleForme += (butsPerMatch * 3.0) + (passesPerMatch * 1.5);
            } else if ("Milieu".equalsIgnoreCase(poste)) {
                nouvelleForme += (butsPerMatch * 2.0) + (passesPerMatch * 2.5);
            } else { // Défenseur
                nouvelleForme += (butsPerMatch * 1.0) + (passesPerMatch * 1.0);
                // clean sheets bonus for defenders could be added if tracked
            }
        }

        // Forme bornée entre 0 et 9.99 (DB column is DECIMAL(3,2))
        return Math.min(9.99, Math.max(0.0, nouvelleForme));
    }

    public void recalculerFormeAuto() {
        this.forme = calculForme();
    }

    public void afficherStats() {
        System.out.println("=== Stats Joueur: " + getNomComplet() + " ===");
        System.out.println("Numéro: " + numero);
        System.out.println("Poste: " + poste);
        System.out.println("Âge: " + age);
        System.out.println("Buts: " + buts);
        System.out.println("Passes: " + passes);
        System.out.println("Cartons: " + cartons);
        System.out.println("Minutes jouées: " + minutesJouees);
        System.out.println("Clean Sheets: " + cleanSheets);
        System.out.println("Saves: " + saves);
        System.out.println("Forme: " + String.format("%.2f", forme) + "/10");
    }

    public void ajouterPerformance(int butsMark, int passesReusies, int minutesJouees) {
        this.buts += butsMark;
        this.passes += passesReusies;
        this.minutesJouees += minutesJouees;
        // Augmenter la forme si bonne performance - deprecated, utiliser
        // recalculerFormeAuto
        recalculerFormeAuto();
    }

    public void ajouterCarton() {
        this.cartons++;
    }

    public String getNomComplet() {
        return nom + " " + prenom;
    }

    private String statut = "Disponible"; // Ajout du champ pour persistance

    // Compatibility with legacy code: now using real field
    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    // ========== GETTERS & SETTERS ==========

    public int getIdJoueur() {
        return idJoueur;
    }

    public void setIdJoueur(int idJoueur) {
        this.idJoueur = idJoueur;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public int getButs() {
        return buts;
    }

    public void setButs(int buts) {
        this.buts = buts;
        recalculerFormeAuto();
    }

    public int getPasses() {
        return passes;
    }

    public void setPasses(int passes) {
        this.passes = passes;
        recalculerFormeAuto();
    }

    public int getCartons() {
        return cartons;
    }

    public void setCartons(int cartons) {
        this.cartons = cartons;
    }

    public int getMinutesJouees() {
        return minutesJouees;
    }

    public void setMinutesJouees(int minutesJouees) {
        this.minutesJouees = minutesJouees;
        recalculerFormeAuto();
    }

    public double getForme() {
        return forme;
    }

    public void setForme(double forme) {
        this.forme = Math.max(0, Math.min(10, forme));
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public int getCleanSheets() {
        return cleanSheets;
    }

    public void setCleanSheets(int cleanSheets) {
        this.cleanSheets = cleanSheets;
        recalculerFormeAuto();
    }

    public int getSaves() {
        return saves;
    }

    public void setSaves(int saves) {
        this.saves = saves;
        recalculerFormeAuto();
    }

    @Override
    public String toString() {
        return "Joueur{" +
                "idJoueur=" + idJoueur +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", poste='" + poste + '\'' +
                ", numero=" + numero +
                ", forme=" + forme +
                '}';
    }
}