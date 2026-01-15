package com.footcoach.services;

import com.footcoach.dao.MatchDAO;
import com.footcoach.models.Match;
import java.time.LocalDateTime;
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
     * Met à jour automatiquement les statuts des matchs basé sur la date/heure
     * - datetime > maintenant → planifié
     * - datetime <= maintenant → en_cours (sauf si déjà terminé manuellement)
     * - datetime + 2 heures < maintenant → terminé
     */
    public void mettreAJourStatutsMatchs() {
        LocalDateTime now = LocalDateTime.now();
        List<Match> matchs = matchDAO.readAll();

        for (Match match : matchs) {
            if (match.getDate() == null)
                continue;

            String currentStatut = match.getStatut();
            String newStatut = null;

            if (match.getDate().isAfter(now)) {
                // Match dans le futur → planifié
                if (!"planifié".equals(currentStatut)) {
                    newStatut = "planifié";
                }
            } else if (match.getDate().plusMinutes(90).isBefore(now)) {
                // Match passé (datetime + 90min < now) → terminé
                if (!"terminé".equals(currentStatut)) {
                    newStatut = "terminé";
                }
            } else {
                // Match en cours (datetime <= now < datetime + 90min)
                if (!"terminé".equals(currentStatut) && !"en_cours".equals(currentStatut)) {
                    newStatut = "en_cours";
                }
            }

            if (newStatut != null) {
                match.setStatut(newStatut);
                matchDAO.update(match);
                System.out.println("✓ Match #" + match.getIdMatch() + " statut → " + newStatut);
            }
        }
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
    public Match obtenirMatch(int idMatch) {
        return matchDAO.read(idMatch);
    }

    /**
     * Récupère tous les matchs
     */
    public List<Match> obtenirTousLesMatchs() {
        return matchDAO.readAll();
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
    public void supprimerMatch(int idMatch) {
        matchDAO.delete(idMatch);
    }

    /**
     * Récupère les matchs prévus
     */
    public List<Match> obtenirMatchsPrevus() {
        List<Match> all = matchDAO.readAll();
        List<Match> prevus = new java.util.ArrayList<>();
        for (Match m : all) {
            if (m.getStatut() != null && m.getStatut().contains("plan")) {
                prevus.add(m);
            }
        }
        return prevus;
    }

    /**
     * Récupère les matchs terminés
     */
    public List<Match> obtenirMatchsTermines() {
        List<Match> all = matchDAO.readAll();
        List<Match> termines = new java.util.ArrayList<>();
        for (Match m : all) {
            if ("terminé".equalsIgnoreCase(m.getStatut()) || "termine".equalsIgnoreCase(m.getStatut())) {
                termines.add(m);
            }
        }
        return termines;
    }

    /**
     * Enregistre le résultat d'un match
     */
    public void enregistrerResultat(int idMatch, int scoreEquipe, int scoreAdversaire) {
        Match match = matchDAO.read(idMatch);
        if (match != null) {
            match.setScoreEquipe(scoreEquipe);
            match.setScoreAdversaire(scoreAdversaire);
            match.terminer();
            matchDAO.update(match);
        }
    }

    /**
     * Obtient les derniers matchs joués
     */
    public List<Match> obtenirDerniersMatchs(int limit) {
        List<Match> tousLesMatchs = obtenirTousLesMatchs();
        return tousLesMatchs.stream()
                .sorted((m1, m2) -> {
                    if (m1.getDate() != null && m2.getDate() != null) {
                        return m2.getDate().compareTo(m1.getDate());
                    }
                    return 0;
                })
                .limit(limit)
                .collect(java.util.stream.Collectors.toList());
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
        return match != null &&
                match.getDate() != null &&
                match.getAdversaire() != null && !match.getAdversaire().isEmpty();
    }

    /**
     * Vérifie si un créneau horaire est disponible pour un match.
     * Un créneau est indisponible si un autre match est prévu dans une fenêtre de 2
     * heures autour.
     *
     * @param date           La date et l'heure du match proposé
     * @param excludeMatchId L'ID du match à exclure de la vérification (pour la
     *                       modification), ou null pour une création
     * @return true si le créneau est libre, false sinon
     */
    public boolean estCreneauDisponible(LocalDateTime date, Integer excludeMatchId) {
        if (date == null)
            return false;

        List<Match> tousLesMatchs = obtenirTousLesMatchs();
        LocalDateTime debutFenetre = date.minusHours(2);
        LocalDateTime finFenetre = date.plusHours(2);

        for (Match match : tousLesMatchs) {
            // Ignorer le match qu'on est en train de modifier
            if (excludeMatchId != null && match.getIdMatch() == excludeMatchId) {
                continue;
            }

            LocalDateTime dateMatch = match.getDate();
            if (dateMatch != null) {
                // Vérifier s'il y a chevauchement
                // Un match existe si sa date est STRICTEMENT après debutFenetre ET STRICTEMENT
                // avant finFenetre
                // Ex: Nouveau match à 14:00. Fenêtre [12:00, 16:00].
                // Un match à 12:00 est OK (finisse à 14:00).
                // Un match à 16:00 est OK (commence à 16:00).
                // Un match à 13:00 est KO.
                // Un match à 15:00 est KO.
                if (dateMatch.isAfter(debutFenetre) && dateMatch.isBefore(finFenetre)) {
                    return false;
                }
            }
        }
        return true;
    }
}