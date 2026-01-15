package com.footcoach.utils;

import com.footcoach.config.ConnectionPoolManager;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class DBInspector {
    public static void main(String[] args) {
        try {
            Connection conn = ConnectionPoolManager.getInstance().getConnection();
            if (conn == null) {
                System.err.println("✗ Connexion null");
                return;
            }

            System.out.println("✓ Connexion active. URL: " + conn.getMetaData().getURL());
            System.out.println("Listing tables in current schema:");
            try (Statement st = conn.createStatement()) {
                ResultSet rs = st.executeQuery("SHOW TABLES");
                while (rs.next()) {
                    System.out.println(" - " + rs.getString(1));
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur DBInspector: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
