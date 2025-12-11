package com.footcoach.services;

import com.footcoach.dao.EntrainementDAO;
import com.footcoach.models.Entrainement;
import com.footcoach.models.Joueur;
import java.util.List;

/**
 * Service métier pour la gestion des Entraînements
 */
public class EntrainementService {
    
    private EntrainementDAO entrainementDAO;
    
    public EntrainementService() {
        this.entrainementDAO = new EntrainementDAO();
    }
    
    /**
     * Crée un nouvel entraînement
     */
    public void creerEntrainement(Entrainement entrainement) {
        if (entrainement != null && isValideEntrainement(entrainement)) {
            entrainementDAO.create(entrainement);
        } else {
            System.out.println("✗ Données de l'entraînement invalides");
        }
    }
    
    /**
     * Récupère un entraînement par ID
     */
    public Entrainement obtenirEntrainement(String idEntrainement) {
        return entrainementDAO.getById(idEntrainement);
    }
    
    /**
     * Récupère tous les entraînements
     */
    public List<Entrainement> obtenirTousLesEntrainements() {
        return entrainementDAO.getAll();
    }
    
    /**
     * Met à jour un entraînement
     */
    public void modifierEntrainement(Entrainement entrainement) {
        if (entrainement != null && isValideEntrainement(entrainement)) {
            entrainementDAO.update(entrainement);
        }
    }
    
    /**
     * Supprime un entraînement
     */
    public void supprimerEntrainement(String idEntrainement) {
        entrainementDAO.delete(idEntrainement);
    }
    
    /**
     * Ajoute un joueur à un entraînement
     */
    public void ajouterJoueurEntrainement(String idEntrainement, String idJoueur) {
        entrainementDAO.ajouterParticipant(idEntrainement, idJoueur);
        System.out.println("✓ Joueur ajouté à l'entraînement");
    }
    
    /**
     * Récupère les participants d'un entraînement
     */
    public List<Joueur> obtenirParticipants(String idEntrainement) {
        return entrainementDAO.getParticipants(idEntrainement);
    }
    
    /**
     * Valide un entraînement comme effectué
     */
    public void validerEntrainement(String idEntrainement) {
        Entrainement entrainement = entrainementDAO.getById(idEntrainement);
        if (entrainement != null) {
            entrainement.validerEntrainement();
            entrainementDAO.update(entrainement);
        }
    }
    
    /**
     * Calcule le taux de présence pour un entraînement
     */
    public double calculerTauxPresence(String idEntrainement, int totalJoueurs) {
        Entrainement entrainement = entrainementDAO.getById(idEntrainement);
        if (entrainement != null) {
            return entrainement.getTauxPresence(totalJoueurs);
        }
        return 0;
    }
    
    /**
     * Valide les données d'un entraînement
     */
    private boolean isValideEntrainement(Entrainement entrainement) {
        return entrainement.getIdEntrainement() != null && !entrainement.getIdEntrainement().isEmpty() &&
               entrainement.getDate() != null &&
               entrainement.getType() != null && !entrainement.getType().isEmpty() &&
               entrainement.getDuree() > 0;
    }
}