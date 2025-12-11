package com.footcoach.models;

/**
 * Classe représentant un Joueur dans le système
 */
public class Joueur {
    
    private String idJoueur;
    private String nom;
    private String prenom;
    private int age;
    private String poste; // Gardien, Défenseur, Milieu, Attaquant
    private int numero;
    private int buts;
    private int passes;
    private int cartons; // Cartons jaunes et rouges
    private int minutesJouees;
    private double forme; // Forme actuelle (0-10)
    private String statut; // Disponible, Blessé, Suspendu
    private long dateNaissance;
    
    // ========== CONSTRUCTEURS ==========
    
    public Joueur() {
        this.forme = 7.0;
        this.statut = "Disponible";
        this.buts = 0;
        this.passes = 0;
        this.cartons = 0;
        this.minutesJouees = 0;
    }
    
    public Joueur(String idJoueur, String nom, String prenom, int age,
                  String poste, int numero, long dateNaissance) {
        this();
        this.idJoueur = idJoueur;
        this.nom = nom;
        this.prenom = prenom;
        this.age = age;
        this.poste = poste;
        this.numero = numero;
        this.dateNaissance = dateNaissance;
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    public double calculForme() {
        // Forme basée sur les performances récentes, statut de blessure, etc.
        if ("Blessé".equals(statut)) {
            return Math.max(0, forme - 3);
        }
        return forme;
    }
    
    public void afficherStats() {
        System.out.println("=== Stats Joueur: " + getNomComplet() + " ===");
        System.out.println("Poste: " + poste);
        System.out.println("Buts: " + buts);
        System.out.println("Passes: " + passes);
        System.out.println("Cartons: " + cartons);
        System.out.println("Minutes jouées: " + minutesJouees);
        System.out.println("Forme: " + String.format("%.2f", forme) + "/10");
    }
    
    public void ajouterPerformance(int butsMark, int passesReusies, int minutesJouees) {
        this.buts += butsMark;
        this.passes += passesReusies;
        this.minutesJouees += minutesJouees;
        // Augmenter la forme si bonne performance
        if (butsMark > 0 || passesReusies > 2) {
            this.forme = Math.min(10, forme + 0.5);
        }
    }
    
    public void ajouterCarton() {
        this.cartons++;
    }
    
    public void enregistrerBlessure() {
        this.statut = "Blessé";
        this.forme = Math.max(1, forme - 2);
    }
    
    public void retourDisponible() {
        this.statut = "Disponible";
    }
    
    public String getNomComplet() {
        return nom + " " + prenom;
    }
    
    // ========== GETTERS & SETTERS ==========
    
    public String getIdJoueur() {
        return idJoueur;
    }
    
    public void setIdJoueur(String idJoueur) {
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
    }
    
    public int getPasses() {
        return passes;
    }
    
    public void setPasses(int passes) {
        this.passes = passes;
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
    }
    
    public double getForme() {
        return forme;
    }
    
    public void setForme(double forme) {
        this.forme = Math.max(0, Math.min(10, forme));
    }
    
    public String getStatut() {
        return statut;
    }
    
    public void setStatut(String statut) {
        this.statut = statut;
    }
    
    public long getDateNaissance() {
        return dateNaissance;
    }
    
    public void setDateNaissance(long dateNaissance) {
        this.dateNaissance = dateNaissance;
    }
    
    @Override
    public String toString() {
        return "Joueur{" +
                "idJoueur='" + idJoueur + '\'' +
                ", nom='" + nom + '\'' +
                ", poste='" + poste + '\'' +
                ", numero=" + numero +
                ", statut='" + statut + '\'' +
                '}';
    }
}