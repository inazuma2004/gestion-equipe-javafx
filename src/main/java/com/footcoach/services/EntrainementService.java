package com.footcoach.services;

import com.footcoach.dao.EntrainementDAO;
import com.footcoach.models.Entrainement;
// import com.footcoach.models.Joueur;
import com.footcoach.utils.Constants;
import java.time.LocalDateTime;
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
     * Met à jour automatiquement les statuts des entraînements basé sur la
     * date/heure
     * - datetime > maintenant → planifié
     * - datetime <= maintenant < datetime + duree → en_cours
     * - datetime + duree <= maintenant → complété
     */
    public void mettreAJourStatutsEntrainements() {
        LocalDateTime now = LocalDateTime.now();
        List<Entrainement> entrainements = entrainementDAO.readAll();

        for (Entrainement ent : entrainements) {
            if (ent.getDate() == null)
                continue;

            String currentStatut = ent.getStatut();
            String newStatut = null;

            LocalDateTime endTime = ent.getDate().plusMinutes(ent.getDuree());

            if (ent.getDate().isAfter(now)) {
                // Entrainement dans le futur → planifié
                if (!"planifié".equals(currentStatut)) {
                    newStatut = "planifié";
                }
            } else if (endTime.isBefore(now) || endTime.isEqual(now)) {
                // Entrainement terminé (datetime + duree <= now) → complété
                if (!"complété".equals(currentStatut)) {
                    newStatut = "complété";
                }
            } else {
                // Entrainement en cours (datetime <= now < datetime + duree)
                if (!"complété".equals(currentStatut) && !"en_cours".equals(currentStatut)) {
                    newStatut = "en_cours";
                }
            }

            if (newStatut != null) {
                ent.setStatut(newStatut);
                entrainementDAO.update(ent);
                System.out.println("✓ Entraînement #" + ent.getIdEnt() + " statut → " + newStatut);
            }
        }
    }

    /**
     * Statistiques des entraînements
     */
    public java.util.Map<String, Integer> getStatistiquesEntrainements() {
        List<Entrainement> all = entrainementDAO.readAll();
        int planifies = 0, enCours = 0, completes = 0;

        for (Entrainement e : all) {
            String s = e.getStatut();
            if ("planifié".equals(s))
                planifies++;
            else if ("en_cours".equals(s))
                enCours++;
            else if ("complété".equals(s))
                completes++;
        }

        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        stats.put("planifies", planifies);
        stats.put("enCours", enCours);
        stats.put("completes", completes);
        stats.put("total", all.size());
        return stats;
    }

    /**
     * Crée un nouvel entraînement
     */
    public boolean creerEntrainement(Entrainement entrainement) {
        if (entrainement == null || !isValideEntrainement(entrainement)) {
            throw new IllegalArgumentException("Données de l'entraînement invalides");
        }
        entrainementDAO.create(entrainement);
        return true;
    }

    /**
     * Récupère un entraînement par ID
     */
    public Entrainement obtenirEntrainement(int idEntrainement) {
        return entrainementDAO.read(idEntrainement);
    }

    /**
     * Récupère tous les entraînements
     */
    public List<Entrainement> obtenirTousLesEntrainements() {
        return entrainementDAO.readAll();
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
    public void supprimerEntrainement(int idEntrainement) {
        entrainementDAO.delete(idEntrainement);
    }

    // Methodes legacy supprimees

    /**
     * Valide un entraînement comme effectué
     */
    public void validerEntrainement(int idEntrainement) {
        Entrainement entrainement = entrainementDAO.read(idEntrainement);
        if (entrainement != null) {
            entrainement.validerEntrainement();
            entrainementDAO.update(entrainement);
        }
    }

    /**
     * Calcule le taux de présence pour un entraînement
     */
    public double calculerTauxPresence(int idEntrainement, int totalJoueurs) {
        Entrainement entrainement = entrainementDAO.read(idEntrainement);
        if (entrainement != null) {
            return entrainement.getTauxPresence(totalJoueurs);
        }
        return 0;
    }

    /**
     * Valide les données d'un entraînement
     */
    private boolean isValideEntrainement(Entrainement entrainement) {
        if (entrainement == null)
            return false;
        if (entrainement.getDate() == null)
            return false;
        if (entrainement.getType() == null || entrainement.getType().isEmpty())
            return false;
        if (entrainement.getDuree() <= 0)
            return false;
        // statut must be one of the DB-canonical values
        String s = entrainement.getStatut();
        return s != null && (s.equals(Constants.STATUT_ENT_PLANIFIE_DB) || s.equals(Constants.STATUT_ENT_EN_COURS_DB)
                || s.equals(Constants.STATUT_ENT_COMPLETE_DB));
    }
}