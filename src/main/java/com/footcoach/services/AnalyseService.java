package com.footcoach.services;

import com.footcoach.models.Joueur;
import com.footcoach.models.Blessure;
import com.footcoach.models.Match;
import java.util.*;
import java.util.stream.Collectors;
import com.footcoach.models.RapportAnalyse;

/**
 * Service d'analyse et de recommandation
 * Génère des rapports d'analyse, des classements, des compositions optimales
 */
public class AnalyseService {

    private JoueurService joueurService;
    private MatchService matchService;
    private BlessureService blessureService;

    public AnalyseService() {
        this.joueurService = new JoueurService();
        this.matchService = new MatchService();
        this.blessureService = new BlessureService();
    }

    /**
     * Génère le classement des meilleurs joueurs
     */
    public List<Joueur> genererClassementMeilleursJoueurs() {
        List<Joueur> joueurs = joueurService.obtenirTousLesJoueurs();

        return joueurs.stream()
                .sorted((j1, j2) -> Double.compare(
                        joueurService.calculerNoteJoueur(j2),
                        joueurService.calculerNoteJoueur(j1)))
                .collect(Collectors.toList());
    }

    /**
     * Génère la meilleure composition 11 (1-4-3-3 formation)
     * Respecte: 1 Gardien, 4 Défenseurs, 3 Milieux, 3 Attaquants
     */
    public List<Joueur> genererMeilleure11() {
        List<Joueur> best11 = new ArrayList<>();
        Map<String, List<Joueur>> composition = genererCompositionParPoste();

        // Flatten the map into a single list
        for (List<Joueur> joueurs : composition.values()) {
            best11.addAll(joueurs);
        }

        return best11;
    }

    /**
     * Génère une composition équilibrée par poste
     * Peut spécifier un schéma tactique (ex: 4-3-3)
     */
    public Map<String, List<Joueur>> genererCompositionParPoste() {
        Map<String, List<Joueur>> composition = new LinkedHashMap<>();

        // 1 Gardien
        List<Joueur> gardiens = joueurService.getMeilleursJoueursByPoste("Gardien", 1);
        composition.put("Gardiens", gardiens);

        // 4 Défenseurs
        List<Joueur> defenseurs = joueurService.getMeilleursJoueursByPoste("Défenseur", 4);
        composition.put("Défenseurs", defenseurs);

        // 3 Milieux
        List<Joueur> milieux = joueurService.getMeilleursJoueursByPoste("Milieu", 3);
        composition.put("Milieux", milieux);

        // 3 Attaquants
        List<Joueur> attaquants = joueurService.getMeilleursJoueursByPoste("Attaquant", 3);
        composition.put("Attaquants", attaquants);

        return composition;
    }

    /**
     * Calcule la forme moyenne de l'équipe
     */
    public double calculerFormeMoyenne() {
        List<Joueur> joueurs = joueurService.obtenirJoueursDisponibles();
        if (joueurs.isEmpty())
            return 0;

        return joueurs.stream()
                .mapToDouble(Joueur::getForme)
                .average()
                .orElse(0);
    }

    /**
     * Génère un rapport d'analyse globale
     */
    public RapportAnalyse genererRapportAnalyseGlobale() {
        // Statistiques joueurs (obtenues si besoin via joueurService)

        // Statistiques matchs
        Map<String, Object> statsMatchs = matchService.calculerStatistiques();

        // Statistiques blessures
        Map<String, Object> statsBlessures = blessureService.getStatistiqueBlessures();

        // Forme moyenne
        double formeMoyenne = calculerFormeMoyenne();

        // État global
        String etatGlobal = determinerEtatGlobal();

        return new RapportAnalyse(etatGlobal, formeMoyenne, statsMatchs, statsBlessures);
    }

    /**
     * Évalue la force de l'équipe
     */
    public String determinerEtatGlobal() {
        double formeMoyenne = calculerFormeMoyenne();
        Map<String, Object> statsBlessures = blessureService.getStatistiqueBlessures();

        long blessuresActuelles = ((Number) statsBlessures.get("blessuresActuelles")).longValue();
        long totalJoueurs = ((Number) statsBlessures.getOrDefault("totalJoueurs", 1L)).longValue();

        double tauxBlessure = blessuresActuelles * 100.0 / (totalJoueurs == 0 ? 1 : totalJoueurs);

        if (formeMoyenne >= 7.5 && tauxBlessure < 10) {
            return "Excellent";
        } else if (formeMoyenne >= 6.5 && tauxBlessure < 20) {
            return "Bon";
        } else if (formeMoyenne >= 5.5 && tauxBlessure < 30) {
            return "Moyen";
        } else {
            return "Faible";
        }
    }

    /**
     * Génère les joueurs à suivre (blessures, fatigue)
     */
    public List<Joueur> obtenirJoueursAuRisque() {
        List<Joueur> joueursAuRisque = new ArrayList<>();
        List<Joueur> joueurs = joueurService.obtenirTousLesJoueurs();

        // 1) Ajouter les joueurs actuellement blessés
        try {
            var blessures = blessureService.obtenirBlessuresActuelles();
            for (var b : blessures) {
                if (b.getJoueur() != null) {
                    joueursAuRisque.add(b.getJoueur());
                } else {
                    // fallback: récupérer depuis joueurService
                    Joueur j = joueurService.obtenirJoueur(b.getIdJoueur());
                    if (j != null)
                        joueursAuRisque.add(j);
                }
            }
        } catch (Exception e) {
            // ignore and continue
        }

        // 2) Ajouter joueurs en mauvaise forme ou avec cartons (éviter doublons)
        for (Joueur joueur : joueurs) {
            if (joueur == null)
                continue;
            boolean already = joueursAuRisque.stream().anyMatch(j -> j.getIdJoueur() == joueur.getIdJoueur());
            if (already)
                continue;
            if (joueur.getForme() < 5 || joueur.getCartons() >= 4) {
                joueursAuRisque.add(joueur);
            }
        }

        return joueursAuRisque;
    }

    /**
     * Calcule les statistiques par poste
     */
    public Map<String, Map<String, Double>> getStatistiquesByPoste() {
        Map<String, Map<String, Double>> stats = new HashMap<>();

        String[] postes = { "Gardien", "Défenseur", "Milieu", "Attaquant" };

        for (String poste : postes) {
            List<Joueur> joueurs = joueurService.obtenirJoueursByPoste(poste);

            Map<String, Double> postestats = new HashMap<>();
            postestats.put("nombre", (double) joueurs.size());
            postestats.put("formeMoyenne", joueurs.stream()
                    .mapToDouble(Joueur::getForme)
                    .average()
                    .orElse(0));
            postestats.put("totalButs", (double) joueurs.stream()
                    .mapToInt(Joueur::getButs)
                    .sum());

            stats.put(poste, postestats);
        }

        return stats;
    }

    /**
     * Obtient les joueurs disponibles (non blessés)
     */
    public List<Joueur> obtenirJoueursDisponibles() {
        List<Joueur> joueurs = joueurService.obtenirTousLesJoueurs();
        try {
            var blessures = blessureService.obtenirBlessuresActuelles();
            java.util.Set<Integer> idsBlesses = new java.util.HashSet<>();
            for (var b : blessures) {
                idsBlesses.add(b.getIdJoueur());
            }

            return joueurs.stream()
                    .filter(j -> !idsBlesses.contains(j.getIdJoueur()))
                    .sorted((j1, j2) -> Double.compare(j2.getForme(), j1.getForme()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            // fallback: return all players sorted by forme if blessure service fails
            return joueurs.stream()
                    .sorted((j1, j2) -> Double.compare(j2.getForme(), j1.getForme()))
                    .collect(Collectors.toList());
        }
    }

    /**
     * Obtient les blessures actuelles
     */
    public List<Blessure> obtenirBlessuresActuelles() {
        try {
            return blessureService.obtenirBlessuresActuelles();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Obtient les derniers matchs joués
     */
    public List<Match> obtenirDerniersMatchs(int limit) {
        try {
            return matchService.obtenirDerniersMatchs(limit);
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    /**
     * Obtient les tous les joueurs
     */
    public List<Joueur> obtenirTousLesJoueurs() {
        return joueurService.obtenirTousLesJoueurs();
    }

    /**
     * Obtient les statistiques par poste en format simplifié
     */
    public Map<String, Object> obtenirStatistiquesParPoste() {
        Map<String, Object> result = new HashMap<>();
        List<Joueur> joueurs = joueurService.obtenirTousLesJoueurs();

        // Gardiens
        List<Joueur> gardiens = joueurs.stream()
                .filter(j -> j.getPoste() != null && j.getPoste().contains("Gardien"))
                .collect(Collectors.toList());
        result.put("gardiens_count", gardiens.size());
        result.put("gardiens_forme", gardiens.stream()
                .mapToDouble(Joueur::getForme).average().orElse(0.0));

        // Défenseurs
        List<Joueur> defenseurs = joueurs.stream()
                .filter(j -> j.getPoste() != null && j.getPoste().contains("Défenseur"))
                .collect(Collectors.toList());
        result.put("defenseurs_count", defenseurs.size());
        result.put("defenseurs_forme", defenseurs.stream()
                .mapToDouble(Joueur::getForme).average().orElse(0.0));

        // Milieu
        List<Joueur> milieu = joueurs.stream()
                .filter(j -> j.getPoste() != null && j.getPoste().contains("Milieu"))
                .collect(Collectors.toList());
        result.put("milieu_count", milieu.size());
        result.put("milieu_forme", milieu.stream()
                .mapToDouble(Joueur::getForme).average().orElse(0.0));

        // Attaquants
        List<Joueur> attaquants = joueurs.stream()
                .filter(j -> j.getPoste() != null && j.getPoste().contains("Attaquant"))
                .collect(Collectors.toList());
        result.put("attaquants_count", attaquants.size());
        result.put("attaquants_forme", attaquants.stream()
                .mapToDouble(Joueur::getForme).average().orElse(0.0));

        return result;
    }
}