package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.Match;
import com.footcoach.utils.Constants;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * DAO pour la gestion des Matchs
 * Utilise le pool de connexions
 */
public class MatchDAO implements IDAO<Match> {

    private static final Logger LOGGER = Logger.getLogger(MatchDAO.class.getName());
    private final ConnectionPoolManager poolManager;

    public MatchDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }

    @Override
    public void create(Match match) {
        String query = "INSERT INTO match_foot (date, adversaire, scoreEquipe, scoreAdversaire, statut, id_coach) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(match.getDate()));
                pstmt.setString(2, match.getAdversaire());
                pstmt.setInt(3, match.getScoreEquipe());
                pstmt.setInt(4, match.getScoreAdversaire());
                // validate/mapping statut to DB-canonical values
                String statutVal = match.getStatut();
                if (!Constants.STATUT_MATCH_PREVU_DB.equals(statutVal)
                        && !Constants.STATUT_MATCH_EN_COURS_DB.equals(statutVal)
                        && !Constants.STATUT_MATCH_TERMINE_DB.equals(statutVal)) {
                    statutVal = Constants.STATUT_MATCH_PREVU_DB;
                }
                LOGGER.info("→ Inserting match.statut='" + statutVal + "'");
                pstmt.setString(5, statutVal);
                pstmt.setInt(6, match.getIdCoach());

                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    match.setIdMatch(rs.getInt(1));
                    LOGGER.info("✓ Match créé avec ID: " + match.getIdMatch());
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur création Match: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public Match read(int id) {
        String query = "SELECT * FROM match_foot WHERE id_match = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapRowToMatch(rs);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Match: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }

    @Override
    public List<Match> readAll() {
        List<Match> matchs = new ArrayList<>();
        String query = "SELECT * FROM match_foot ORDER BY date DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    matchs.add(mapRowToMatch(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Matchs: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return matchs;
    }

    @Override
    public void update(Match match) {
        String query = "UPDATE match_foot SET date = ?, adversaire = ?, scoreEquipe = ?, " +
                "scoreAdversaire = ?, statut = ?, id_coach = ? WHERE id_match = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setTimestamp(1, java.sql.Timestamp.valueOf(match.getDate()));
                pstmt.setString(2, match.getAdversaire());
                pstmt.setInt(3, match.getScoreEquipe());
                pstmt.setInt(4, match.getScoreAdversaire());
                // validate/mapping statut to DB-canonical values
                String statutValUpd = match.getStatut();
                if (!Constants.STATUT_MATCH_PREVU_DB.equals(statutValUpd)
                        && !Constants.STATUT_MATCH_EN_COURS_DB.equals(statutValUpd)
                        && !Constants.STATUT_MATCH_TERMINE_DB.equals(statutValUpd)) {
                    statutValUpd = Constants.STATUT_MATCH_PREVU_DB;
                }
                LOGGER.info("→ Updating match.statut='" + statutValUpd + "' for id=" + match.getIdMatch());
                pstmt.setString(5, statutValUpd);
                pstmt.setInt(6, match.getIdCoach());
                pstmt.setInt(7, match.getIdMatch());

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Match mis à jour");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur mise à jour Match: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public void delete(int id) {
        String query = "DELETE FROM match_foot WHERE id_match = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Match supprimé");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur suppression Match: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    /**
     * Récupère les matchs d'un coach
     */
    public List<Match> getMatchsByCoach(int idCoach) {
        List<Match> matchs = new ArrayList<>();
        String query = "SELECT * FROM match_foot WHERE id_coach = ? ORDER BY date DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idCoach);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    matchs.add(mapRowToMatch(rs));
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

        return matchs;
    }

    private Match mapRowToMatch(ResultSet rs) throws SQLException {
        int idMatch = rs.getInt("id_match");
        LocalDateTime date = rs.getTimestamp("date").toLocalDateTime();
        String adversaire = rs.getString("adversaire");
        int scoreEquipe = rs.getInt("scoreEquipe");
        int scoreAdversaire = rs.getInt("scoreAdversaire");
        String statut = rs.getString("statut");
        int idCoach = rs.getInt("id_coach");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null
                ? rs.getTimestamp("dateCreation").toLocalDateTime()
                : LocalDateTime.now();

        return new Match(idMatch, date, adversaire, scoreEquipe, scoreAdversaire, statut, idCoach, dateCreation);
    }
}
