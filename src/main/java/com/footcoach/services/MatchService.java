package com.footcoach.services;

import com.footcoach.dao.MatchDAO;
import com.footcoach.models.Match;
import java.util.List;

/**
 * Service métier pour la gestion des Matchs
 */
public class MatchService {
    
    private MatchDAO matchDAO;
    
    public MatchService() {
        this.matchDAO = new MatchDAO();
    }
    
    /**
     * Crée un nouveau match
     */
    public void creerMatch(Match match) {
        if (match != null && isValideMatch(match)) {
            matchDAO.create(match);
        } else {
            System.out.println("✗ Données du match invalides");
        }
    }
    
    /**
     * Récupère un match par ID
     */
    public Match obtenirMatch(String idMatch) {
        return matchDAO.getById(idMatch);
    }
    
    /**
     * Récupère tous les matchs
     */
    public List<Match> obtenirTousLesMatchs() {
        return matchDAO.getAll();
    }
    
    /**
     * Met à jour un match
     */
    public void modifierMatch(Match match) {
        if (match != null && isValideMatch(match)) {
            matchDAO.update(match);
        }
    }
    
    /**
     * Supprime un match
     */
    public void supprimerMatch(String idMatch) {
        matchDAO.delete(idMatch);
    }
    
    /**
     * Récupère les matchs prévus
     */
    public List<Match> obtenirMatchsPrevus() {
        return matchDAO.getMatchsPrevus();
    }
    
    /**
     * Récupère les matchs terminés
     */
    public List<Match> obtenirMatchsTermines() {
        return matchDAO.getMatchsTermines();
    }
    
    /**
     * Enregistre le résultat d'un match
     */
    public void enregistrerResultat(String idMatch, int scoreEquipe, int scoreAdversaire) {
        Match match = matchDAO.getById(idMatch);
        if (match != null) {
            match.enregistrerResultat(scoreEquipe, scoreAdversaire);
            matchDAO.update(match);
        }
    }
    
    /**
     * Calcule les statistiques générales
     */
    public java.util.Map<String, Object> calculerStatistiques() {
        List<Match> matchsTermines = obtenirMatchsTermines();
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        int victoires = 0;
        int nuls = 0;
        int defaites = 0;
        int totalButs = 0;
        
        for (Match match : matchsTermines) {
            if (match.getScoreEquipe() > match.getScoreAdversaire()) {
                victoires++;
            } else if (match.getScoreEquipe() < match.getScoreAdversaire()) {
                defaites++;
            } else {
                nuls++;
            }
            totalButs += match.getScoreEquipe();
        }
        
        stats.put("matchsJoues", matchsTermines.size());
        stats.put("victoires", victoires);
        stats.put("nuls", nuls);
        stats.put("defaites", defaites);
        stats.put("totalButs", totalButs);
        stats.put("tauxVictoires", matchsTermines.isEmpty() ? 0 : (victoires * 100.0 / matchsTermines.size()));
        
        return stats;
    }
    
    /**
     * Valide les données d'un match
     */
    private boolean isValideMatch(Match match) {
        return match.getIdMatch() != null && !match.getIdMatch().isEmpty() &&
               match.getDate() != null &&
               match.getAdversaire() != null && !match.getAdversaire().isEmpty();
    }
}