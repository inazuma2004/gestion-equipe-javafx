package com.footcoach.services;

import com.footcoach.dao.JoueurDAO;
import com.footcoach.models.Joueur;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import com.footcoach.utils.Constants;

/**
 * Service métier pour la gestion des Joueurs
 * Contient la logique de gestion des joueurs
 */
public class JoueurService {

    private JoueurDAO joueurDAO;

    // ========== CONSTRUCTEUR ==========

    public JoueurService() {
        this.joueurDAO = new JoueurDAO();
    }

    /**
     * Obtient le statut courant d'un joueur (canonique) en se basant
     * sur les blessures actives. Retourne une valeur de Constants.
     */
    public String obtenirStatutJoueur(int idJoueur) {
        Joueur j = joueurDAO.read(idJoueur);
        return j != null ? j.getStatut() : Constants.STATUT_DISPONIBLE;
    }

    // ========== OPÉRATIONS CRUD ==========

    /**
     * Crée un nouveau joueur
     */
    public void creerJoueur(Joueur joueur) {
        if (joueur != null && isValideJoueur(joueur)) {
            joueurDAO.create(joueur);
        } else {
            System.out.println("✗ Données du joueur invalides");
        }
    }

    /**
     * Récupère un joueur par son ID
     */
    public Joueur obtenirJoueur(int idJoueur) {
        return joueurDAO.read(idJoueur);
    }

    /**
     * Récupère tous les joueurs
     */
    public List<Joueur> obtenirTousLesJoueurs() {
        return joueurDAO.readAll();
    }

    /**
     * Met à jour un joueur
     */
    public void modifierJoueur(Joueur joueur) {
        if (joueur != null && isValideJoueur(joueur)) {
            joueurDAO.update(joueur);
        }
    }

    /**
     * Supprime un joueur
     */
    public void supprimerJoueur(int idJoueur) {
        joueurDAO.delete(idJoueur);
    }

    // ========== MÉTHODES MÉTIER ==========

    /**
     * Récupère les joueurs disponibles (non blessés)
     */
    public List<Joueur> obtenirJoueursDisponibles() {
        return joueurDAO.getJoueursDisponibles();
    }

    /**
     * Récupère les joueurs par poste
     */
    public List<Joueur> obtenirJoueursByPoste(String poste) {
        return joueurDAO.getJoueursByPoste(poste);
    }

    /**
     * Génère une composition optimale (11 meilleurs joueurs)
     * Basée sur la forme et le poste
     */
    public List<Joueur> genererCompositionOptimale() {
        List<Joueur> joueurs = obtenirJoueursDisponibles();

        if (joueurs.isEmpty()) {
            System.out.println("✗ Aucun joueur disponible");
            return new java.util.ArrayList<>();
        }

        // Trier par forme décroissante et sélectionner les 11 meilleurs
        return joueurs.stream()
                .sorted(Comparator.comparingDouble(Joueur::getForme).reversed())
                .limit(11)
                .collect(Collectors.toList());
    }

    /**
     * Récupère les meilleurs joueurs par poste
     */
    public List<Joueur> getMeilleursJoueursByPoste(String poste, int nombre) {
        return joueurDAO.getJoueursByPoste(poste).stream()
                .sorted(Comparator.comparingDouble(Joueur::getForme).reversed())
                .limit(nombre)
                .collect(Collectors.toList());
    }

    /**
     * Calcule la note globale d'un joueur
     * Basée sur les stats et la forme
     */
    public double calculerNoteJoueur(Joueur joueur) {
        if (joueur == null)
            return 0;

        double note = 0;
        double formeFactor = joueur.getForme() / 10.0 * 20; // 20 points
        double butsFactor = Math.min(joueur.getButs() / 30.0 * 20, 20); // 20 points
        double passesFactor = Math.min(joueur.getPasses() / 100.0 * 30, 30); // 30 points
        double cartonsFactor = Math.max(0, 30 - (joueur.getCartons() * 5)); // 30 points (pénalité)

        note = formeFactor + butsFactor + passesFactor + cartonsFactor;

        return Math.min(100, Math.max(0, note));
    }

    /**
     * Enregistre une performance de joueur
     */
    public void enregistrerPerformance(int idJoueur, int butsMark, int passesReusies, int minutesJouees) {
        Joueur joueur = joueurDAO.read(idJoueur);
        if (joueur != null) {
            joueur.ajouterPerformance(butsMark, passesReusies, minutesJouees);
            joueurDAO.update(joueur);
            System.out.println("✓ Performance enregistrée pour " + joueur.getNomComplet());
        }
    }

    /**
     * Marque un carton jaune/rouge
     */
    public void ajouterCarton(int idJoueur) {
        Joueur joueur = joueurDAO.read(idJoueur);
        if (joueur != null) {
            joueur.ajouterCarton();
            joueurDAO.update(joueur);
        }
    }

    /**
     * Récupère les statistiques globales de l'équipe
     */
    public java.util.Map<String, Object> getStatistiquesEquipe() {
        List<Joueur> joueurs = obtenirTousLesJoueurs();
        java.util.Map<String, Object> stats = new java.util.HashMap<>();

        int totalButs = joueurs.stream().mapToInt(Joueur::getButs).sum();
        int totalPasses = joueurs.stream().mapToInt(Joueur::getPasses).sum();
        double formeMoyenne = joueurs.stream().mapToDouble(Joueur::getForme).average().orElse(0);
        int joueursDisponibles = new JoueurDAO().getJoueursDisponibles().size();

        stats.put("totalJoueurs", joueurs.size());
        stats.put("joueursDisponibles", joueursDisponibles);
        stats.put("joueursBlesss", joueurs.size() - joueursDisponibles);
        stats.put("totalButs", totalButs);
        stats.put("totalPasses", totalPasses);
        stats.put("formeMoyenne", formeMoyenne);

        return stats;
    }

    // ========== VALIDATIONS ==========

    /**
     * Valide les données d'un joueur
     */
    private boolean isValideJoueur(Joueur joueur) {
        return joueur != null &&
                joueur.getNom() != null && !joueur.getNom().isEmpty() &&
                joueur.getPrenom() != null && !joueur.getPrenom().isEmpty() &&
                joueur.getAge() > 0 &&
                joueur.getPoste() != null && !joueur.getPoste().isEmpty();
    }
}