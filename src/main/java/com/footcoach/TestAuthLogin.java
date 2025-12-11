package com.footcoach;

import com.footcoach.services.AuthService;

public class TestAuthLogin {
    public static void main(String[] args) {
        System.out.println("== Test AuthService.login ==");
        AuthService auth = new AuthService();

        String email = "admin@footcoach.com";
        String password = "admin123";

        System.out.println("Attempting login for " + email + " / " + password);
        boolean ok = auth.login(email, password);
        System.out.println("Login result: " + ok);
        if (ok) {
            System.out.println("User role: " + auth.getRoleUtilisateurConnecte());
        }
    }
}
