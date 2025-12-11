package com.footcoach;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour générer des hashes de mots de passe
 * À exécuter manuellement pour obtenir le hash d'un mot de passe
 */
public class PasswordHashGenerator {
    public static void main(String[] args) {
        String password = "pass123";
        String hash = BCrypt.hashpw(password, BCrypt.gensalt(12));
        System.out.println("=== Password Hash Generator ===");
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        System.out.println("Length: " + hash.length());
        System.out.println("\nVerification test: " + BCrypt.checkpw(password, hash));
        System.out.println("\nCopie ce hash dans la base de données:");
        System.out.println("UPDATE Coachs SET motDePasse = '" + hash + "' WHERE email = 'jean.dupont@footcoach.com';");
    }
}
