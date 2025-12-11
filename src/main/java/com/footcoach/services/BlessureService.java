package com.footcoach.services;

import com.footcoach.dao.BlessureDAO;
import com.footcoach.models.Blessure;
import com.footcoach.models.Joueur;
import java.util.List;

/**
 * Service métier pour la gestion des Blessures
 */
public class BlessureService {
    
    private BlessureDAO blessureDAO;
    private JoueurService joueurService;
    
    public BlessureService() {
        this.blessureDAO = new BlessureDAO();
        this.joueurService = new JoueurService();
    }
    
    /**
     * Enregistre une nouvelle blessure
     */
    public void enregistrerBlessure(Blessure blessure) {
        if (blessure != null && isValideBlessure(blessure)) {
            blessureDAO.create(blessure);
            // Marquer le joueur comme blessé
            if (blessure.getJoueur() != null) {
                Joueur joueur = blessure.getJoueur();
                joueur.enregistrerBlessure();
                joueurService.modifierJoueur(joueur);
            }
        } else {
            System.out.println("✗ Données de la blessure invalides");
        }
    }
    
    /**
     * Récupère une blessure par ID
     */
    public Blessure obtenirBlessure(String idBlessure) {
        return blessureDAO.getById(idBlessure);
    }
    
    /**
     * Récupère toutes les blessures
     */
    public List<Blessure> obtenirToutesBlessures() {
        return blessureDAO.getAll();
    }
    
    /**
     * Met à jour une blessure
     */
    public void modifierBlessure(Blessure blessure) {
        if (blessure != null && isValideBlessure(blessure)) {
            blessureDAO.update(blessure);
        }
    }
    
    /**
     * Supprime une blessure
     */
    public void supprimerBlessure(String idBlessure) {
        blessureDAO.delete(idBlessure);
    }
    
    /**
     * Récupère les blessures actuelles (actives)
     */
    public List<Blessure> obtenirBlessuresActuelles() {
        return blessureDAO.getBlessuresActuelles();
    }
    
    /**
     * Récupère les blessures d'un joueur spécifique
     */
    public List<Blessure> obtenirBlessuresByJoueur(String idJoueur) {
        return blessureDAO.getBlessuresByJoueur(idJoueur);
    }
    
    /**
     * Enregistre le retour d'un joueur (fin de blessure)
     */
    public void enregistrerRetour(String idBlessure, java.time.LocalDate dateRetour) {
        Blessure blessure = blessureDAO.getById(idBlessure);
        if (blessure != null) {
            blessure.enregistrerRetour(dateRetour);
            blessureDAO.update(blessure);
            
            // Marquer le joueur comme disponible
            if (blessure.getJoueur() != null) {
                Joueur joueur = blessure.getJoueur();
                joueur.retourDisponible();
                joueurService.modifierJoueur(joueur);
                System.out.println("✓ Retour confirmé: " + joueur.getNomComplet());
            }
        }
    }
    
    /**
     * Calcule les jours restants avant le retour estimé
     */
    public int calculerJoursRestants(String idBlessure) {
        Blessure blessure = blessureDAO.getById(idBlessure);
        if (blessure != null) {
            return blessure.getJoursRestants();
        }
        return -1;
    }
    
    /**
     * Récupère les statistiques des blessures
     */
    public java.util.Map<String, Object> getStatistiqueBlessures() {
        List<Blessure> blessureActuelles = obtenirBlessuresActuelles();
        List<Blessure> toutesLesBlessures = obtenirToutesBlessures();
        
        java.util.Map<String, Object> stats = new java.util.HashMap<>();
        
        // Compter par gravité
        int graves = (int) blessureActuelles.stream().filter(b -> b.getGravite() >= 4).count();
        int legeres = (int) blessureActuelles.stream().filter(b -> b.getGravite() <= 2).count();
        int moyennes = blessureActuelles.size() - graves - legeres;
        
        stats.put("blessuresActuelles", blessureActuelles.size());
        stats.put("blessuresGraves", graves);
        stats.put("blessuresMoyennes", moyennes);
        stats.put("blessuresLegeres", legeres);
        stats.put("totalHistorique", toutesLesBlessures.size());
        
        return stats;
    }
    
    /**
     * Valide les données d'une blessure
     */
    private boolean isValideBlessure(Blessure blessure) {
        return blessure.getIdBlessure() != null && !blessure.getIdBlessure().isEmpty() &&
               blessure.getJoueur() != null &&
               blessure.getType() != null && !blessure.getType().isEmpty() &&
               blessure.getZone() != null && !blessure.getZone().isEmpty() &&
               blessure.getDateDebut() != null &&
               blessure.getDateRetourEstimee() != null &&
               blessure.getGravite() >= 1 && blessure.getGravite() <= 5;
    }
}