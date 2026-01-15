package com.footcoach.services;

import com.footcoach.dao.BlessureDAO;
import com.footcoach.dao.JoueurDAO;
import com.footcoach.models.Blessure;
import com.footcoach.models.Joueur;
import com.footcoach.utils.Constants;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service métier pour la gestion des Blessures
 */
public class BlessureService {

    private BlessureDAO blessureDAO;
    private JoueurDAO joueurDAO;
    private JoueurService joueurService;

    public BlessureService() {
        this.blessureDAO = new BlessureDAO();
        this.joueurDAO = new JoueurDAO();
        this.joueurService = new JoueurService();
    }

    /**
     * Met à jour automatiquement les statuts des blessures
     * Si dateRetour <= maintenant → statut = guérie
     */
    public void mettreAJourStatutsBlessures() {
        LocalDateTime now = LocalDateTime.now();
        List<Blessure> blessures = blessureDAO.readAll();

        for (Blessure b : blessures) {
            if ("active".equals(b.getStatut()) && b.getDateRetour() != null) {
                if (!b.getDateRetour().isAfter(now)) {
                    b.setStatut("guérie");
                    blessureDAO.update(b);

                    // SYNC: Restore player status to Disponible
                    Joueur joueur = joueurDAO.read(b.getIdJoueur());
                    if (joueur != null) {
                        joueur.setStatut(Constants.STATUT_DISPONIBLE);
                        joueurDAO.update(joueur);
                        System.out.println("✓ Joueur " + joueur.getNomComplet() + " rétabli à Disponible");
                    }

                    System.out.println("✓ Blessure #" + b.getIdBles() + " auto-guérie (date retour passée)");
                }
            }
        }
    }

    /**
     * Compte des blessures actives et guéries pour statistiques
     */
    public java.util.Map<String, Integer> getCompteursBlessures() {
        List<Blessure> all = blessureDAO.readAll();
        int actives = 0;
        int gueries = 0;

        for (Blessure b : all) {
            if ("active".equals(b.getStatut())) {
                actives++;
            } else if ("guérie".equals(b.getStatut())) {
                gueries++;
            }
        }

        java.util.Map<String, Integer> result = new java.util.HashMap<>();
        result.put("actives", actives);
        result.put("gueries", gueries);
        result.put("total", all.size());
        return result;
    }

    /**
     * Enregistre une nouvelle blessure
     */
    public boolean enregistrerBlessure(Blessure blessure) {
        if (blessure != null && isValideBlessure(blessure)) {
            blessureDAO.create(blessure);
            if (blessure.getIdBles() > 0) {
                // SYNC: Update player status to Blessé
                Joueur joueur = joueurDAO.read(blessure.getIdJoueur());
                if (joueur != null) {
                    joueur.setStatut(Constants.STATUT_BLESSE);
                    joueurDAO.update(joueur);
                    System.out.println("✓ Joueur " + joueur.getNomComplet() + " marqué comme Blessé");
                }
                return true;
            }
            return false;
        } else {
            System.out.println("✗ Données de la blessure invalides");
            return false;
        }
    }

    /**
     * Récupère une blessure par ID
     */
    public Blessure obtenirBlessure(int idBlessure) {
        Blessure b = blessureDAO.read(idBlessure);
        if (b != null) {
            try {
                b.setJoueur(joueurService.obtenirJoueur(b.getIdJoueur()));
            } catch (Exception ex) {
                // ignore
            }
        }
        return b;
    }

    /**
     * Récupère toutes les blessures
     */
    public List<Blessure> obtenirToutesBlessures() {
        var list = blessureDAO.readAll();
        for (Blessure b : list) {
            try {
                b.setJoueur(joueurService.obtenirJoueur(b.getIdJoueur()));
            } catch (Exception ex) {
                // ignore
            }
        }
        return list;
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
    public void supprimerBlessure(int idBlessure) {
        blessureDAO.delete(idBlessure);
    }

    /**
     * Récupère les blessures actuelles (actives)
     */
    public List<Blessure> obtenirBlessuresActuelles() {
        var list = blessureDAO.getBlessuresActives();
        for (Blessure b : list) {
            try {
                b.setJoueur(joueurService.obtenirJoueur(b.getIdJoueur()));
            } catch (Exception ex) {
                // ignore
            }
        }
        return list;
    }

    /**
     * Récupère les blessures d'un joueur spécifique
     */
    public List<Blessure> obtenirBlessuresByJoueur(int idJoueur) {
        var list = blessureDAO.getBlessuresByJoueur(idJoueur);
        for (Blessure b : list) {
            try {
                b.setJoueur(joueurService.obtenirJoueur(b.getIdJoueur()));
            } catch (Exception ex) {
                // ignore
            }
        }
        return list;
    }

    /**
     * Enregistre le retour d'un joueur (fin de blessure)
     */
    public void enregistrerRetour(int idBlessure, java.time.LocalDateTime dateRetour) {
        Blessure blessure = blessureDAO.read(idBlessure);
        if (blessure != null) {
            blessure.setDateRetour(dateRetour);
            blessure.setStatut("guérie");
            blessureDAO.update(blessure);

            // SYNC: Restore player status to Disponible
            Joueur joueur = joueurDAO.read(blessure.getIdJoueur());
            if (joueur != null) {
                joueur.setStatut(Constants.STATUT_DISPONIBLE);
                joueurDAO.update(joueur);
                System.out.println("✓ Retour confirmé: " + joueur.getNomComplet() + " → Disponible");
            }
        }
    }

    /**
     * Calcule les jours restants avant le retour estimé
     */
    public int calculerJoursRestants(int idBlessure) {
        Blessure blessure = blessureDAO.read(idBlessure);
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

        // La nouvelle table `blessure` ne contient plus de champ gravité.
        // On se contente de retourner un résumé simple : toutes les blessures actives.
        int graves = 0;
        int legeres = 0;
        int moyennes = blessureActuelles.size();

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
        // dateRetour peut être NULL dans le schéma; exiger seulement id_joueur et type
        return blessure != null &&
                blessure.getIdJoueur() > 0 &&
                blessure.getType() != null && !blessure.getType().isEmpty();
    }

    /**
     * Vérifie si un joueur a déjà une blessure active
     * 
     * @param idJoueur l'ID du joueur à vérifier
     * @return true si le joueur a une blessure active, false sinon
     */
    public boolean joueurEstBlesse(int idJoueur) {
        List<Blessure> blessuresActives = blessureDAO.getBlessuresActives();
        for (Blessure b : blessuresActives) {
            if (b.getIdJoueur() == idJoueur) {
                return true;
            }
        }
        return false;
    }

    /**
     * Récupère la liste des joueurs qui n'ont pas de blessure active
     * 
     * @return liste des joueurs disponibles (non blessés)
     */
    public List<Joueur> obtenirJoueursNonBlesses() {
        List<Joueur> tousLesJoueurs = joueurService.obtenirTousLesJoueurs();
        List<Blessure> blessuresActives = blessureDAO.getBlessuresActives();

        // Créer un set des IDs des joueurs blessés pour une recherche O(1)
        java.util.Set<Integer> idsBlessés = new java.util.HashSet<>();
        for (Blessure b : blessuresActives) {
            idsBlessés.add(b.getIdJoueur());
        }

        // Filtrer les joueurs non blessés
        List<Joueur> joueursNonBlesses = new java.util.ArrayList<>();
        for (Joueur j : tousLesJoueurs) {
            if (!idsBlessés.contains(j.getIdJoueur())) {
                joueursNonBlesses.add(j);
            }
        }

        return joueursNonBlesses;
    }
}