package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.EntrainementJoueurAssignment;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class EntrainementJoueurAssignmentDAO {
    private static final Logger LOGGER = Logger.getLogger(EntrainementJoueurAssignmentDAO.class.getName());
    private final ConnectionPoolManager poolManager;

    public EntrainementJoueurAssignmentDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }

    public List<EntrainementJoueurAssignment> findByEntrainement(int idEnt) {
        List<EntrainementJoueurAssignment> list = new ArrayList<>();
        String query = "SELECT * FROM entrainement_joueur_assignment WHERE id_ent = ?";
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idEnt);
                try (ResultSet rs = pstmt.executeQuery()) {
                    while (rs.next()) {
                        EntrainementJoueurAssignment e = new EntrainementJoueurAssignment();
                        e.setId(rs.getLong("id"));
                        e.setIdEnt(rs.getInt("id_ent"));
                        e.setIdJoueur(rs.getInt("id_joueur"));
                        e.setPresent(rs.getBoolean("present"));
                        e.setNote(rs.getString("note"));
                        e.setExercice(rs.getString("exercice"));
                        Timestamp t = rs.getTimestamp("dateCreation");
                        if (t != null) e.setDateCreation(t.toLocalDateTime());
                        list.add(e);
                    }
                }
            }
        } catch (InterruptedException ex) {
            LOGGER.severe("Pool error: " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException ex) {
            LOGGER.warning("Could not query assignment table: " + ex.getMessage());
            // fallback: return empty list (legacy table may be used)
        } finally {
            if (conn != null) poolManager.returnConnection(conn);
        }
        return list;
    }

    public void saveAssignment(EntrainementJoueurAssignment a) {
        String upsert = "INSERT INTO entrainement_joueur_assignment (id_ent, id_joueur, present, note, exercice) VALUES (?, ?, ?, ?, ?) " +
                        "ON DUPLICATE KEY UPDATE present = VALUES(present), note = VALUES(note), exercice = VALUES(exercice)";
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(upsert, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, a.getIdEnt());
                pstmt.setInt(2, a.getIdJoueur());
                pstmt.setBoolean(3, a.isPresent());
                pstmt.setString(4, a.getNote());
                pstmt.setString(5, a.getExercice());
                pstmt.executeUpdate();
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) a.setId(rs.getLong(1));
                }
            }
        } catch (InterruptedException ex) {
            LOGGER.severe("Pool error: " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException ex) {
            LOGGER.severe("Could not save assignment: " + ex.getMessage());
            throw new RuntimeException(ex);
        } finally {
            if (conn != null) poolManager.returnConnection(conn);
        }
    }

    public void deleteAssignmentsForEntrainement(int idEnt) {
        String query = "DELETE FROM entrainement_joueur_assignment WHERE id_ent = ?";
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idEnt);
                pstmt.executeUpdate();
            }
        } catch (InterruptedException ex) {
            LOGGER.severe("Pool error: " + ex.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException ex) {
            LOGGER.warning("Could not delete assignments: " + ex.getMessage());
        } finally {
            if (conn != null) poolManager.returnConnection(conn);
        }
    }
}
