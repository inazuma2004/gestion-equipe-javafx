package com.footcoach.services;

import com.footcoach.dao.PersonneDAO;
import com.footcoach.models.Personne;

/**
 * Service d'authentification
 * Gère la connexion des utilisateurs (Coach et Staff)
 */
public class AuthService {

    private PersonneDAO personneDAO;
    private static Personne utilisateurConnecte; // shared across instances to act as session

    // ========== CONSTRUCTEUR ==========

    public AuthService() {
        this.personneDAO = new PersonneDAO();
        // keep utilisateurConnecte static/shared; leave as is
    }

    // ========== MÉTHODES ==========

    /**
     * Authentifie un utilisateur par email et mot de passe
     */
    public boolean login(String email, String motDePasse) {
        if (email == null || email.isEmpty() || motDePasse == null || motDePasse.isEmpty()) {
            System.out.println("✗ Email ou mot de passe vide");
            return false;
        }

        try {
            Personne personne = personneDAO.authentifier(email, motDePasse);

            if (personne != null) {
                AuthService.utilisateurConnecte = personne;
                System.out.println("✓ Authentification réussie: " + personne.getNomComplet());
                return true;
            } else {
                System.out.println("✗ Email ou mot de passe incorrect");
                return false;
            }
        } catch (Exception e) {
            System.err.println("✗ Erreur lors de l'authentification: " + e.getMessage());
            System.err.println("✗ Assurez-vous que la base de données est accessible");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Déconnecte l'utilisateur actuel
     */
    public void logout() {
        if (AuthService.utilisateurConnecte != null) {
            System.out.println("✓ Déconnexion: " + AuthService.utilisateurConnecte.getNomComplet());
            AuthService.utilisateurConnecte = null;
        }
    }

    /**
     * Retourne l'utilisateur actuellement connecté
     */
    public Personne getUtilisateurConnecte() {
        return AuthService.utilisateurConnecte;
    }

    /**
     * Vérifie si un utilisateur est connecté
     */
    public boolean isConnected() {
        return AuthService.utilisateurConnecte != null;
    }

    /**
     * Retourne le rôle de l'utilisateur connecté
     */
    public String getRoleUtilisateurConnecte() {
        if (utilisateurConnecte == null) {
            return null;
        }
        return AuthService.utilisateurConnecte.getRole();
    }

    /**
     * Vérifie si l'utilisateur connecté est un Coach
     */
    /**
     * Vérifie si l'utilisateur connecté est un Coach
     */
    public boolean isCoach() {
        return isConnected() && "COACH".equalsIgnoreCase(getRoleUtilisateurConnecte());
    }

    /**
     * Vérifie si l'utilisateur connecté est du Staff
     */
    public boolean isStaff() {
        return isConnected() && "STAFF".equalsIgnoreCase(getRoleUtilisateurConnecte());
    }

    /**
     * Vérifie si l'utilisateur connecté est un Admin
     */
    public boolean isAdmin() {
        return isConnected() && "ADMIN".equalsIgnoreCase(getRoleUtilisateurConnecte());
    }
}