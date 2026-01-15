package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.Entrainement;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * DAO pour la gestion des Entraînements
 * Utilise le pool de connexions
 */
public class EntrainementDAO implements IDAO<Entrainement> {

    private static final Logger LOGGER = Logger.getLogger(EntrainementDAO.class.getName());
    private final ConnectionPoolManager poolManager;

    public EntrainementDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }

    @Override
    public void create(Entrainement entrainement) {
        String query = "INSERT INTO entrainement (date, type, duree, id_coach, statut) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(entrainement.getDate()));
                pstmt.setString(2, entrainement.getType());
                pstmt.setInt(3, entrainement.getDuree());
                pstmt.setInt(4, entrainement.getIdCoach());
                pstmt.setString(5, entrainement.getStatut());

                // Debug logging: show statut value and its bytes
                try {
                    String statut = entrainement.getStatut();
                    LOGGER.info("[DEBUG] Inserting statut='" + statut + "' length="
                            + (statut != null ? statut.length() : 0));
                    if (statut != null) {
                        byte[] bs = statut.getBytes(StandardCharsets.UTF_8);
                        LOGGER.info("[DEBUG] statut bytes (UTF-8): " + Arrays.toString(bs));
                    }
                } catch (Exception ex) {
                    LOGGER.warning("[DEBUG] could not log statut bytes: " + ex.getMessage());
                }

                int affected = pstmt.executeUpdate();
                if (affected == 0) {
                    throw new SQLException("Insertion failed, no rows affected.");
                }

                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        entrainement.setIdEnt(rs.getInt(1));
                        LOGGER.info("✓ Entraînement créé avec ID: " + entrainement.getIdEnt());
                    }
                }
            }
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur création Entraînement: " + e.getMessage());
            throw new RuntimeException(e);
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public Entrainement read(int id) {
        String query = "SELECT * FROM entrainement WHERE id_ent = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapRowToEntrainement(rs);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Entraînement: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }

    @Override
    public List<Entrainement> readAll() {
        List<Entrainement> entrainements = new ArrayList<>();
        String query = "SELECT * FROM entrainement ORDER BY date DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    entrainements.add(mapRowToEntrainement(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Entraînements: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return entrainements;
    }

    @Override
    public void update(Entrainement entrainement) {
        String query = "UPDATE entrainement SET date = ?, type = ?, duree = ?, " +
                "id_coach = ?, statut = ? WHERE id_ent = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(entrainement.getDate()));
                pstmt.setString(2, entrainement.getType());
                pstmt.setInt(3, entrainement.getDuree());
                pstmt.setInt(4, entrainement.getIdCoach());
                pstmt.setString(5, entrainement.getStatut());
                pstmt.setInt(6, entrainement.getIdEnt());

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Entraînement mis à jour");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur mise à jour Entraînement: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public void delete(int id) {
        String query = "DELETE FROM entrainement WHERE id_ent = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Entraînement supprimé");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur suppression Entraînement: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    /**
     * Récupère les entraînements par coach
     */
    public List<Entrainement> getEntraînementsByCoach(int idCoach) {
        List<Entrainement> entrainements = new ArrayList<>();
        String query = "SELECT * FROM entrainement WHERE id_coach = ? ORDER BY date DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idCoach);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    entrainements.add(mapRowToEntrainement(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return entrainements;
    }

    // Methodes legacy supprimees (table entrainement_joueur n'existe plus)

    private Entrainement mapRowToEntrainement(ResultSet rs) throws SQLException {
        int idEnt = rs.getInt("id_ent");
        LocalDateTime date = rs.getTimestamp("date").toLocalDateTime();
        String type = rs.getString("type");
        int duree = rs.getInt("duree");
        int idCoach = rs.getInt("id_coach");
        String statut = rs.getString("statut");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null
                ? rs.getTimestamp("dateCreation").toLocalDateTime()
                : LocalDateTime.now();

        return new Entrainement(idEnt, date, type, duree, idCoach, statut, dateCreation);
    }
}
