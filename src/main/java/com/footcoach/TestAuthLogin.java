package com.footcoach;

import com.footcoach.services.AuthService;

public class TestAuthLogin {
    public static void main(String[] args) {
        System.out.println("== Test AuthService.login ==");
        AuthService auth = new AuthService();

        // Test multiple seeded accounts. Update or add emails/passwords as needed.
        String[][] tests = new String[][] {
            {"admin@footcoach.com", "admin123"},
            {"zidane@football.fr", "password123"},
            {"blanc@football.fr", "password123"}
        };

        for (String[] t : tests) {
            String email = t[0];
            String password = t[1];
            System.out.println("Attempting login for " + email + " / " + password);
            boolean ok = auth.login(email, password);
            System.out.println("Login result: " + ok);
            if (ok) {
                System.out.println("User role: " + auth.getRoleUtilisateurConnecte());
                auth.logout();
            }
            System.out.println("--------------------------------");
        }
    }
}
