package com.footcoach.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un administrateur (Admin)
 * Hérite de Personne. Permet d'identifier et manipuler un compte admin.
 */
public class Admin extends Personne {

    public Admin() {
        super();
    }

    public Admin(String nom, String prenom, String email, String telephone) {
        super(nom, prenom, email, telephone, "admin");
    }

    public Admin(int idAdmin, String nom, String prenom, String email,
                 String telephone, LocalDateTime dateCreation) {
        super(idAdmin, nom, prenom, email, telephone, "admin", dateCreation);
    }

    @Override
    public boolean authentifier(String motDePasse) {
        // L'authentification est gérée par PersonneDAO/PasswordUtils
        return true;
    }

    @Override
    public void afficherProfil() {
        System.out.println("=== Profil Admin ===");
        System.out.println("ID: " + this.getIdPersonne());
        System.out.println("Nom: " + this.getNomComplet());
        System.out.println("Email: " + this.getEmail());
        System.out.println("Date création: " + this.getDateCreation());
    }
}
