package com.footcoach.models;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.footcoach.utils.Constants;

/**
 * Classe représentant une séance d'Entraînement
 * Alignée avec la table entrainement
 */
public class Entrainement {

    private int idEnt;
    private LocalDateTime date;
    private String type;
    private int duree;
    private int idCoach;
    private String statut;
    private LocalDateTime dateCreation;

    private Coach coach;
    private List<Joueur> participants;

    public Entrainement() {
        this.participants = new ArrayList<>();
        this.statut = Constants.STATUT_ENT_PLANIFIE_DB;
        this.dateCreation = LocalDateTime.now();
    }

    public Entrainement(LocalDateTime date, String type, int duree, int idCoach) {
        this();
        this.date = date;
        this.type = type;
        this.duree = duree;
        this.idCoach = idCoach;
    }

    public Entrainement(int idEnt, LocalDateTime date, String type, int duree,
            int idCoach, String statut, LocalDateTime dateCreation) {
        this.idEnt = idEnt;
        this.date = date;
        this.type = type;
        this.duree = duree;
        this.idCoach = idCoach;
        this.statut = statut;
        this.dateCreation = dateCreation;
        this.participants = new ArrayList<>();
    }

    public void ajouterParticipant(Joueur joueur) {
        if (!participants.contains(joueur)) {
            participants.add(joueur);
        }
    }

    public void retirerParticipant(Joueur joueur) {
        participants.remove(joueur);
    }

    public int getNombreParticipants() {
        return participants.size();
    }

    public void validerEntrainement() {
        this.statut = Constants.STATUT_ENT_COMPLETE_DB;
    }

    public double getTauxPresence(int totalJoueurs) {
        if (totalJoueurs <= 0)
            return 0;
        return (getNombreParticipants() * 100.0) / totalJoueurs;
    }

    // Getters & Setters
    public int getIdEnt() {
        return idEnt;
    }

    public void setIdEnt(int idEnt) {
        this.idEnt = idEnt;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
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

    public int getIdCoach() {
        return idCoach;
    }

    public void setIdCoach(int idCoach) {
        this.idCoach = idCoach;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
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

    public List<Joueur> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Joueur> participants) {
        this.participants = participants;
    }

    @Override
    public String toString() {
        return "Entrainement{" + "id=" + idEnt + ", date=" + date +
                ", type='" + type + '\'' + ", statut='" + statut + '\'' + '}';
    }
}
