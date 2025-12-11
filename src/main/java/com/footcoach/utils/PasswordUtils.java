package com.footcoach.utils;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utilitaire pour gérer le hachage et la vérification des mots de passe
 * Utilise BCrypt pour une sécurité maximale
 */
public class PasswordUtils {
    
    /**
     * Hache un mot de passe en clair
     * @param plainPassword le mot de passe en clair
     * @return le mot de passe haché
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe ne peut pas être vide");
        }
        // BCrypt avec 12 rounds (coût de calcul élevé pour plus de sécurité)
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }
    
    /**
     * Vérifie si un mot de passe en clair correspond au mot de passe haché
     * @param plainPassword le mot de passe en clair à vérifier
     * @param hashedPassword le mot de passe haché stocké en base
     * @return true si les mots de passe correspondent, false sinon
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            System.err.println("⚠ Erreur lors de la vérification du mot de passe: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Teste la classe (à exécuter manuellement si besoin)
     */
    public static void main(String[] args) {
        String password = "pass123";
        String hashed = hashPassword(password);
        System.out.println("Mot de passe original: " + password);
        System.out.println("Mot de passe haché: " + hashed);
        System.out.println("Vérification correcte: " + verifyPassword(password, hashed));
        System.out.println("Vérification incorrecte: " + verifyPassword("wrongpassword", hashed));
    }
}
