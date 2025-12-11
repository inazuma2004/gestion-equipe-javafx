package com.footcoach;

import com.footcoach.dao.DatabaseConnection;
import com.footcoach.utils.PasswordUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminPasswordChecker {
    public static void main(String[] args) {
        System.out.println("== Admin password check utility ==");
        String email = "admin@footcoach.com";
        String plain = "admin123";

        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            if (conn == null || conn.isClosed()) {
                System.err.println("ERROR: DB connection not available");
                return;
            }

            String q = "SELECT motDePasse FROM Coachs WHERE email = ?";
            try (PreparedStatement ps = conn.prepareStatement(q)) {
                ps.setString(1, email);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    String stored = rs.getString("motDePasse");
                    System.out.println("Email: " + email);
                    System.out.println("Stored hash: " + stored);
                    System.out.println("Length: " + (stored==null?0:stored.length()));
                    boolean ok = PasswordUtils.verifyPassword(plain, stored);
                    System.out.println("Password '"+plain+"' matches stored: " + ok);
                } else {
                    System.out.println("No coach found with email: " + email);
                }
            }
        } catch (Exception e) {
            System.err.println("Exception: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
