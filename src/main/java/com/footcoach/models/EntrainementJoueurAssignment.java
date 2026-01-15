package com.footcoach.models;

import java.time.LocalDateTime;

public class EntrainementJoueurAssignment {
    private long id;
    private int idEnt;
    private int idJoueur;
    private boolean present;
    private String note;
    private String exercice;
    private LocalDateTime dateCreation;

    public EntrainementJoueurAssignment() {}

    public EntrainementJoueurAssignment(long id, int idEnt, int idJoueur, boolean present, String note, String exercice) {
        this.id = id;
        this.idEnt = idEnt;
        this.idJoueur = idJoueur;
        this.present = present;
        this.note = note;
        this.exercice = exercice;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public int getIdEnt() { return idEnt; }
    public void setIdEnt(int idEnt) { this.idEnt = idEnt; }
    public int getIdJoueur() { return idJoueur; }
    public void setIdJoueur(int idJoueur) { this.idJoueur = idJoueur; }
    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public String getExercice() { return exercice; }
    public void setExercice(String exercice) { this.exercice = exercice; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
