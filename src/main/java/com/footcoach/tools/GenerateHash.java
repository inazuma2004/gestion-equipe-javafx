package com.footcoach.tools;

import com.footcoach.utils.PasswordUtils;

/**
 * Petit utilitaire pour générer un hash BCrypt depuis la ligne de commande
 * Usage: java -cp target/FootCoachManager-1.0.0.jar;target/dependency/* com.footcoach.tools.GenerateHash "MyP@ssw0rd"
 */
public class GenerateHash {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: GenerateHash <password>");
            System.exit(1);
        }
        String pwd = args[0];
        String hash = PasswordUtils.hashPassword(pwd);
        System.out.println(hash);
    }
}
