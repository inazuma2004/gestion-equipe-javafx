package com.footcoach.tests;

import org.mindrot.jbcrypt.BCrypt;

public class TestPasswordHash {
    public static void main(String[] args) {
        System.out.println("============================================");
        System.out.println("TEST: BCrypt Password Hashing & Verification");
        System.out.println("============================================\n");
        
        String plainPassword = "pass123";
        
        // Le hash stocké en base
        String hashedInDB = "$2a$12$R9h7cIPz0gi.URNNX3kh2OPST9/PgBkqquzi.Ss8KIUgO2t0jKDqe";
        
        System.out.println("Plain Password: " + plainPassword);
        System.out.println("Hash in DB:     " + hashedInDB);
        System.out.println("Hash Length:    " + hashedInDB.length());
        
        System.out.println("\n--- VERIFICATION TEST ---");
        
        // Test 1: Vérifier le mot de passe correct
        boolean test1 = BCrypt.checkpw(plainPassword, hashedInDB);
        System.out.println("✓ Password 'pass123' matches DB hash: " + test1);
        
        // Test 2: Vérifier un mauvais mot de passe
        boolean test2 = BCrypt.checkpw("pass12", hashedInDB);
        System.out.println("✗ Password 'pass12' matches DB hash: " + test2);
        
        // Test 3: Générer un nouveau hash pour comparaison
        System.out.println("\n--- GENERATE NEW HASH ---");
        String newHash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
        System.out.println("Generated hash: " + newHash);
        System.out.println("Matches DB hash: " + newHash.equals(hashedInDB));
        boolean test3 = BCrypt.checkpw(plainPassword, newHash);
        System.out.println("'pass123' matches generated hash: " + test3);
        
        System.out.println("\n============================================");
        System.out.println("CONCLUSION: " + (test1 ? "BCRYPT WORKS CORRECTLY" : "BCRYPT HAS ISSUES"));
        System.out.println("============================================");
    }
}
