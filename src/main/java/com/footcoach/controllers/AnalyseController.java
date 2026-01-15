package com.footcoach.controllers;

import com.footcoach.services.AnalyseService;
import com.footcoach.models.Joueur;
import com.footcoach.models.Blessure;
import com.footcoach.models.Match;
import com.footcoach.models.RapportAnalyse;
import com.footcoach.utils.SceneManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.Map;

/**
 * Contrôleur pour les Analyses et Recommandations
 * Affiche les statistiques, classements et compositions optimales
 */
public class AnalyseController {

    @FXML
    private Label etatGlobalLabel;

    @FXML
    private Label formeLabel;

    @FXML
    private Label victoriresLabel;

    @FXML
    private Label blessuresLabel;

    @FXML
    private TextArea analysisTextArea;

    @FXML
    private TextArea recommendationsTextArea;

    @FXML
    private TextArea matchHistoryTextArea;

    @FXML
    private TextArea injuryTextArea;

    @FXML
    private TextArea riskTextArea;

    @FXML
    private TextArea availableTextArea;

    @FXML
    private Label gardiensLabel;

    @FXML
    private Label defenseursLabel;

    @FXML
    private Label milieuLabel;

    @FXML
    private Label attaquantsLabel;

    @FXML
    private Button rafraichirButton;

    @FXML
    private Button exportButton;

    @FXML
    private Button retourButton;

    @FXML
    private Button retourTabButton;

    private AnalyseService analyseService;
    private com.footcoach.services.JoueurService joueurService;
    private com.footcoach.services.MatchService matchService;
    private com.footcoach.services.BlessureService blessureService;
    private com.footcoach.services.EntrainementService entrainementService;
    private SceneManager sceneManager;

    @FXML
    public void initialize() {
        this.analyseService = new AnalyseService();
        this.joueurService = new com.footcoach.services.JoueurService();
        this.matchService = new com.footcoach.services.MatchService();
        this.blessureService = new com.footcoach.services.BlessureService();
        this.entrainementService = new com.footcoach.services.EntrainementService();
        this.sceneManager = SceneManager.getInstance();

        // Mettre à jour automatiquement tous les statuts
        matchService.mettreAJourStatutsMatchs();
        blessureService.mettreAJourStatutsBlessures();
        entrainementService.mettreAJourStatutsEntrainements();

        rafraichirButton.setOnAction(event -> {
            // Rafraîchir les statuts avant de charger les analyses
            matchService.mettreAJourStatutsMatchs();
            blessureService.mettreAJourStatutsBlessures();
            entrainementService.mettreAJourStatutsEntrainements();
            chargerAnalyses();
        });
        retourButton.setOnAction(event -> sceneManager.showDashboard());
        // top-tab retour button
        if (retourTabButton != null)
            retourTabButton.setOnAction(event -> sceneManager.showDashboard());
        exportButton.setOnAction(event -> exporterAnalyses());

        chargerAnalyses();
    }

    /**
     * Charge et affiche les analyses
     */
    private void chargerAnalyses() {
        try {
            // Rapport global
            RapportAnalyse rapport = analyseService.genererRapportAnalyseGlobale();

            afficherRapportGlobal(rapport);
            afficherStatistiquesDetaillees();
            afficherAnalysesGlobales();
            afficherRecommandations();
            afficherHistoriqueMatchs();
            afficherDisponiblites();
            afficherStatistiquesParPoste();

            System.out.println("✓ Analyses chargées");
        } catch (Exception e) {
            System.err.println("✗ Erreur lors du chargement des analyses");
            e.printStackTrace();
        }
    }

    /**
     * Affiche le rapport global
     */
    private void afficherRapportGlobal(RapportAnalyse rapport) {
        String etatGlobal = rapport.getEtatGlobal();
        double formeMoyenne = rapport.getFormeMoyenne();

        Map<String, Object> statsMatchs = rapport.getStatsMatchs();
        int victoires = ((Number) statsMatchs.getOrDefault("victoires", 0)).intValue();

        Map<String, Object> statsBlessures = rapport.getStatsBlessures();
        int blessuresActuelles = ((Number) statsBlessures.getOrDefault("blessuresActuelles", 0)).intValue();

        etatGlobalLabel.setText("État Global: " + etatGlobal);
        formeLabel.setText(String.format("Forme Moyenne: %.2f/10", formeMoyenne));
        victoriresLabel.setText("Victoires: " + victoires);
        blessuresLabel.setText("Blessures Actuelles: " + blessuresActuelles);

        // Colorer l'état global
        switch (etatGlobal) {
            case "Excellent":
                etatGlobalLabel.setStyle("-fx-text-fill: #27ae60;");
                break;
            case "Bon":
                etatGlobalLabel.setStyle("-fx-text-fill: #3498db;");
                break;
            case "Moyen":
                etatGlobalLabel.setStyle("-fx-text-fill: #f39c12;");
                break;
            case "Faible":
                etatGlobalLabel.setStyle("-fx-text-fill: #e74c3c;");
                break;
        }
    }

    /**
     * Affiche les statistiques détaillées
     */
    @FXML
    private void afficherStatistiquesDetaillees() {
        try {
            var meilleure11 = analyseService.genererMeilleure11();
            var classement = analyseService.genererClassementMeilleursJoueurs();

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════\n");
            sb.append("           MEILLEURE COMPOSITION (11)\n");
            sb.append("═══════════════════════════════════════════════════\n\n");

            int idx = 1;
            for (var j : meilleure11) {
                sb.append(String.format("%2d. %-25s [%12s] Forme: %.2f/10 | Buts: %d\n",
                        idx++, j.getNomComplet(), j.getPoste(), j.getForme(), j.getButs()));
            }

            sb.append("\n═══════════════════════════════════════════════════\n");
            sb.append("         CLASSEMENT TOP 15 MEILLEURS JOUEURS\n");
            sb.append("═══════════════════════════════════════════════════\n\n");

            int rang = 1;
            for (var joueur : classement) {
                if (rang > 15)
                    break;
                sb.append(String.format("%2d. %-25s [%12s] Forme: %.2f/10\n",
                        rang++, joueur.getNomComplet(), joueur.getPoste(), joueur.getForme()));
            }

            analysisTextArea.setText(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche les analyses globales
     */
    @FXML
    private void afficherAnalysesGlobales() {
        try {
            var allJoueurs = analyseService.obtenirTousLesJoueurs();

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════\n");
            sb.append("           ANALYSES GÉNÉRALES DE L'ÉQUIPE\n");
            sb.append("═══════════════════════════════════════════════════\n\n");

            double formeMoyenne = allJoueurs.stream()
                    .mapToDouble(j -> j.getForme())
                    .average()
                    .orElse(0.0);

            int totalButs = allJoueurs.stream().mapToInt(j -> j.getButs()).sum();
            int totalPasses = allJoueurs.stream().mapToInt(j -> j.getPasses()).sum();

            sb.append(String.format("👥 Total Joueurs: %d\n", allJoueurs.size()));
            sb.append(String.format("⚡ Forme Moyenne: %.2f/10\n", formeMoyenne));
            sb.append(String.format("⚽ Buts Marqués (Saison): %d\n", totalButs));
            sb.append(String.format("🎯 Passes Réussies (Saison): %d\n", totalPasses));
            sb.append(String.format("📊 Moyenne Buts/Joueur: %.2f\n", totalButs / (double) allJoueurs.size()));

            sb.append("\n📈 RÉPARTITION PAR POSTE:\n");
            allJoueurs.stream()
                    .collect(java.util.stream.Collectors.groupingBy(Joueur::getPoste,
                            java.util.stream.Collectors.counting()))
                    .forEach((poste, count) -> sb.append(String.format("   • %s: %d joueurs\n", poste, count)));

            analysisTextArea.appendText("\n\n" + sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche l'historique des 5 derniers matchs
     */
    @FXML
    private void afficherHistoriqueMatchs() {
        try {
            var matchsRecents = analyseService.obtenirDerniersMatchs(5);

            StringBuilder sb = new StringBuilder();
            sb.append("═══════════════════════════════════════════════════\n");
            sb.append("     HISTORIQUE DES 5 DERNIERS MATCHS\n");
            sb.append("═══════════════════════════════════════════════════\n\n");
            if (matchsRecents.isEmpty()) {
                sb.append("Aucun match enregistré");
            } else {
                for (Match m : matchsRecents) {
                    sb.append(String.format("Date: %s | Adversaire: %s\n",
                            m.getDate() == null ? "-" : m.getDate().toString(),
                            m.getAdversaire() == null ? "-" : m.getAdversaire()));
                    sb.append(String.format("Score: %d - %d | Statut: %s\n\n",
                            m.getScoreEquipe(), m.getScoreAdversaire(), m.getStatut()));
                }
            }

            matchHistoryTextArea.setText(sb.toString());
        } catch (Exception e) {
            matchHistoryTextArea.setText("Aucun match enregistré");
        }
    }

    /**
     * Affiche les disponibilités (blessures, joueurs disponibles)
     */
    @FXML
    private void afficherDisponiblites() {
        try {
            var blessuresActuelles = analyseService.obtenirBlessuresActuelles();
            var joueursDisponibles = analyseService.obtenirJoueursDisponibles();
            var joueursAuRisque = analyseService.obtenirJoueursAuRisque();

            // Use canonical joueurService to compute per-player statut

            // Blessures
            StringBuilder sbBless = new StringBuilder();
            sbBless.append("🏥 BLESSURES ACTUELLES (" + blessuresActuelles.size() + ")\n");
            sbBless.append("─────────────────────────────────\n");
            if (blessuresActuelles.isEmpty()) {
                sbBless.append("✓ Aucune blessure actuellement\n");
            } else {
                for (Blessure b : blessuresActuelles) {
                    String joueurNom = "(inconnu)";
                    if (b.getJoueur() != null)
                        joueurNom = b.getJoueur().getNomComplet();
                    sbBless.append(String.format("• %s — %s | Retour estimé: %s | Jours restants: %d\n",
                            joueurNom,
                            b.getType() == null ? "-" : b.getType(),
                            b.getDateRetour() == null ? "-" : b.getDateRetour().toString(),
                            b.getJoursRestants()));
                }
            }
            injuryTextArea.setText(sbBless.toString());

            // Joueurs à surveiller
            StringBuilder sbRisque = new StringBuilder();
            sbRisque.append("⚠️ À SURVEILLER (" + joueursAuRisque.size() + ")\n");
            sbRisque.append("─────────────────────────────────\n");
            joueursAuRisque.forEach(j -> {
                String statut = joueurService.obtenirStatutJoueur(j.getIdJoueur());
                sbRisque.append(String.format("• %s\n  Forme: %.2f/10 | Statut: %s\n",
                        j.getNomComplet(), j.getForme(), statut));
            });
            riskTextArea.setText(sbRisque.toString());

            // Joueurs disponibles
            StringBuilder sbDisp = new StringBuilder();
            sbDisp.append("✅ DISPONIBLES (" + joueursDisponibles.size() + ")\n");
            sbDisp.append("─────────────────────────────────\n");
            joueursDisponibles.stream().limit(12).forEach(j -> sbDisp.append(String.format("• %s [%s] - Forme: %.2f\n",
                    j.getNomComplet(), j.getPoste(), j.getForme())));
            availableTextArea.setText(sbDisp.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche les statistiques par poste
     */
    @FXML
    private void afficherStatistiquesParPoste() {
        try {
            var stats = analyseService.obtenirStatistiquesParPoste();

            gardiensLabel.setText(String.format("Actifs: %d | Moyenne: %.2f/10",
                    stats.getOrDefault("gardiens_count", 0),
                    stats.getOrDefault("gardiens_forme", 0.0)));

            defenseursLabel.setText(String.format("Actifs: %d | Moyenne: %.2f/10",
                    stats.getOrDefault("defenseurs_count", 0),
                    stats.getOrDefault("defenseurs_forme", 0.0)));

            milieuLabel.setText(String.format("Actifs: %d | Moyenne: %.2f/10",
                    stats.getOrDefault("milieu_count", 0),
                    stats.getOrDefault("milieu_forme", 0.0)));

            attaquantsLabel.setText(String.format("Actifs: %d | Moyenne: %.2f/10",
                    stats.getOrDefault("attaquants_count", 0),
                    stats.getOrDefault("attaquants_forme", 0.0)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche les recommandations
     */
    @FXML
    private void afficherClassement() {
        try {
            var classement = analyseService.genererClassementMeilleursJoueurs();

            StringBuilder sb = new StringBuilder();
            sb.append("=== CLASSEMENT DES MEILLEURS JOUEURS ===\n\n");
            int rang = 1;
            for (var joueur : classement) {
                sb.append(String.format("%d. %s - %s (Forme: %.1f)\n",
                        rang, joueur.getNomComplet(), joueur.getPoste(), joueur.getForme()));
                rang++;
                if (rang > 15)
                    break;
            }

            analysisTextArea.appendText("\n\n" + sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche les recommandations
     */
    @FXML
    private void afficherRecommandations() {
        try {
            var joueursAuRisque = analyseService.obtenirJoueursAuRisque();

            StringBuilder sb = new StringBuilder();
            sb.append("=== RECOMMANDATIONS ===\n\n");

            sb.append("⚠ JOUEURS À SURVEILLER (" + joueursAuRisque.size() + "):\n");
            joueursAuRisque.forEach(j -> {
                sb.append(String.format("• %s - Statut: %s, Forme: %.1f\n",
                        j.getNomComplet(), j.getStatut(), j.getForme()));
            });

            sb.append("\n💡 AVIS:\n");
            String etatGlobal = analyseService.determinerEtatGlobal();

            switch (etatGlobal) {
                case "Excellent":
                    sb.append("✓ L'équipe est en excellente forme. Maintenir le rythme!\n");
                    break;
                case "Bon":
                    sb.append("✓ L'équipe performe bien. Continuer les entraînements.\n");
                    break;
                case "Moyen":
                    sb.append("⚠ L'équipe nécessite plus de préparation physique.\n");
                    break;
                case "Faible":
                    sb.append("✗ L'équipe est en mauvaise forme. Augmenter l'intensité des entraînements.\n");
                    break;
            }

            recommendationsTextArea.setText(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Exporte les analyses en fichier texte
     */
    @FXML
    private void exporterAnalyses() {
        try {
            String timestamp = java.time.LocalDateTime.now()
                    .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String filename = "FootCoach_Analyse_" + timestamp + ".txt";
            java.nio.file.Path exportPath = java.nio.file.Paths.get(
                    System.getProperty("user.home"), "Documents", filename);

            StringBuilder content = new StringBuilder();
            content.append("════════════════════════════════════════════════════════════\n");
            content.append("          FOOTCOACH MANAGER - RAPPORT D'ANALYSE\n");
            content.append("          Généré le: ").append(java.time.LocalDateTime.now()).append("\n");
            content.append("════════════════════════════════════════════════════════════\n\n");

            // État global
            content.append("【 ÉTAT GLOBAL 】\n");
            content.append(etatGlobalLabel.getText()).append("\n");
            content.append(formeLabel.getText()).append("\n");
            content.append(victoriresLabel.getText()).append("\n");
            content.append(blessuresLabel.getText()).append("\n\n");

            // Analyses
            content.append("【 ANALYSES DÉTAILLÉES 】\n");
            content.append(analysisTextArea.getText()).append("\n\n");

            // Historique matchs
            content.append("【 HISTORIQUE MATCHS 】\n");
            content.append(matchHistoryTextArea.getText()).append("\n\n");

            // Recommandations
            content.append("【 RECOMMANDATIONS 】\n");
            content.append(recommendationsTextArea.getText()).append("\n\n");

            // Stats par poste
            content.append("【 STATISTIQUES PAR POSTE 】\n");
            content.append("Gardiens: ").append(gardiensLabel.getText()).append("\n");
            content.append("Défenseurs: ").append(defenseursLabel.getText()).append("\n");
            content.append("Milieu: ").append(milieuLabel.getText()).append("\n");
            content.append("Attaquants: ").append(attaquantsLabel.getText()).append("\n");

            // Écrire le fichier
            java.nio.file.Files.writeString(exportPath, content.toString());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Export réussi ✓");
            alert.setHeaderText("Rapport exporté");
            alert.setContentText("Fichier sauvegardé: " + exportPath.toString());
            alert.showAndWait();

            System.out.println("✓ Rapport exporté: " + exportPath);
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur d'export");
            alert.setContentText("Impossible d'exporter: " + e.getMessage());
            alert.showAndWait();
            e.printStackTrace();
        }
    }

    @FXML
    private void retourToDashboard() {
        if (this.sceneManager == null)
            this.sceneManager = SceneManager.getInstance();
        this.sceneManager.showDashboard();
    }
}