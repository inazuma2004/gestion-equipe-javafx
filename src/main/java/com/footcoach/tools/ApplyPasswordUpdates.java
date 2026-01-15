package com.footcoach.tools;

import com.footcoach.config.ConnectionPoolManager;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Utility to apply generated BCrypt password_hash updates to the database.
 * Executes hard-coded UPDATE statements for the seeded users.
 */
public class ApplyPasswordUpdates {

    public static void main(String[] args) {
        String[] updates = new String[] {
            "UPDATE personne SET password_hash = '$2a$12$bLNXlTOmXBPdQCXamQG/KeFIeXDxpEVUlu7YQvaNwMF0HmaiXOvm2' WHERE email = 'zidane@football.fr'",
            "UPDATE personne SET password_hash = '$2a$12$jnG3vRaRHtDnpLWjWDqkHumW3USwL8WEjcEEgScnCDQ4tToL4agFS' WHERE email = 'blanc@football.fr'"
        };

        ConnectionPoolManager pool = ConnectionPoolManager.getInstance();
        Connection conn = null;
        try {
            conn = pool.getConnection();
            if (conn == null) {
                System.err.println("✗ Could not obtain DB connection from pool");
                return;
            }

            conn.setAutoCommit(false);
            try (Statement stmt = conn.createStatement()) {
                for (String sql : updates) {
                    int affected = stmt.executeUpdate(sql);
                    System.out.println("Executed: " + sql + " -> rows affected: " + affected);
                }
            }
            conn.commit();
            System.out.println("✓ Password updates applied successfully");

        } catch (InterruptedException e) {
            System.err.println("✗ Interrupted while getting connection: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            System.err.println("✗ SQL error: " + e.getMessage());
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                System.err.println("✗ Failed rollback: " + ex.getMessage());
            }
        } finally {
            if (conn != null) {
                pool.returnConnection(conn);
            }
        }
    }
}
