package com.footcoach.services;

import com.footcoach.models.Joueur;
import com.footcoach.models.Match;
import java.util.*;
import java.util.stream.Collectors;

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
                joueurService.calculerNoteJoueur(j1)
            ))
            .collect(Collectors.toList());
    }
    
    /**
     * Génère la meilleure composition 11
     */
    public List<Joueur> genererMeilleure11() {
        return joueurService.genererCompositionOptimale();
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
        if (joueurs.isEmpty()) return 0;
        
        return joueurs.stream()
            .mapToDouble(Joueur::getForme)
            .average()
            .orElse(0);
    }
    
    /**
     * Génère un rapport d'analyse globale
     */
    public Map<String, Object> genererRapportAnalyseGlobale() {
        Map<String, Object> rapport = new HashMap<>();
        
        // Statistiques joueurs
        Map<String, Object> statsJoueurs = joueurService.getStatistiquesEquipe();
        rapport.put("statsJoueurs", statsJoueurs);
        
        // Statistiques matchs
        Map<String, Object> statsMatchs = matchService.calculerStatistiques();
        rapport.put("statsMatchs", statsMatchs);
        
        // Statistiques blessures
        Map<String, Object> statsBlessures = blessureService.getStatistiqueBlessures();
        rapport.put("statsBlessures", statsBlessures);
        
        // Forme moyenne
        rapport.put("formeMoyenne", calculerFormeMoyenne());
        
        // État global
        String etatGlobal = determinerEtatGlobal();
        rapport.put("etatGlobal", etatGlobal);
        
        return rapport;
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
        
        for (Joueur joueur : joueurs) {
            // Joueur blessé
            if ("Blessé".equals(joueur.getStatut())) {
                joueursAuRisque.add(joueur);
            }
            // Joueur en mauvaise forme
            else if (joueur.getForme() < 5) {
                joueursAuRisque.add(joueur);
            }
            // Joueur avec trop de cartons
            else if (joueur.getCartons() >= 4) {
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
        
        String[] postes = {"Gardien", "Défenseur", "Milieu", "Attaquant"};
        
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
}