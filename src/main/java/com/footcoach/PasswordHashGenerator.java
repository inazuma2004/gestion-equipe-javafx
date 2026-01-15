package com.footcoach;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour générer des hashes de mots de passe
 * À exécuter manuellement pour obtenir le hash d'un mot de passe
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        // Generate BCrypt hashes for seeded users
        String[] emails = {"zidane@football.fr", "blanc@football.fr"};
        String password = "password123";

        System.out.println("=== Password Hash Generator ===");
        System.out.println("Password: " + password);

        for (String email : emails) {
            String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
            System.out.println("\nUser: " + email);
            System.out.println("Hash: " + hash);
            System.out.println("Verification test: " + BCrypt.checkpw(password, hash));
            System.out.println("SQL: UPDATE personne SET password_hash = '" + hash + "' WHERE email = '" + email + "';");
        }
    }
}
