package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.Blessure;
import com.footcoach.utils.Constants;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * DAO pour la gestion des Blessures
 * Utilise le pool de connexions
 */
public class BlessureDAO implements IDAO<Blessure> {

    private static final Logger LOGGER = Logger.getLogger(BlessureDAO.class.getName());
    private final ConnectionPoolManager poolManager;

    public BlessureDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }

    @Override
    public void create(Blessure blessure) {
        String query = "INSERT INTO blessure (id_joueur, type, dateRetour, statut, id_staff) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, blessure.getIdJoueur());
                pstmt.setString(2, blessure.getType());
                if (blessure.getDateRetour() != null) {
                    pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(blessure.getDateRetour()));
                } else {
                    pstmt.setNull(3, java.sql.Types.TIMESTAMP);
                }
                // Ensure statut matches DB enum
                String statutVal = blessure.getStatut();
                if (!Constants.STATUT_BLESSURE_ACTIVE_DB.equals(statutVal)
                        && !Constants.STATUT_BLESSURE_GUERIE_DB.equals(statutVal)) {
                    statutVal = Constants.STATUT_BLESSURE_ACTIVE_DB;
                }
                LOGGER.info("→ Inserting blessure.statut='" + statutVal + "'");
                pstmt.setString(4, statutVal);
                if (blessure.getIdStaff() > 0) {
                    pstmt.setInt(5, blessure.getIdStaff());
                } else {
                    pstmt.setNull(5, java.sql.Types.INTEGER);
                }

                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    blessure.setIdBles(rs.getInt(1));
                    LOGGER.info("✓ Blessure créée avec ID: " + blessure.getIdBles());
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur création Blessure: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public Blessure read(int id) {
        String query = "SELECT * FROM blessure WHERE id_bles = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapRowToBlessure(rs);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Blessure: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }

    @Override
    public List<Blessure> readAll() {
        List<Blessure> blessures = new ArrayList<>();
        String query = "SELECT * FROM blessure ORDER BY id_bles DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    blessures.add(mapRowToBlessure(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Blessures: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return blessures;
    }

    @Override
    public void update(Blessure blessure) {
        String query = "UPDATE blessure SET id_joueur = ?, type = ?, dateRetour = ?, " +
                "statut = ?, id_staff = ? WHERE id_bles = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, blessure.getIdJoueur());
                pstmt.setString(2, blessure.getType());
                if (blessure.getDateRetour() != null) {
                    pstmt.setTimestamp(3, java.sql.Timestamp.valueOf(blessure.getDateRetour()));
                } else {
                    pstmt.setNull(3, java.sql.Types.TIMESTAMP);
                }
                // Ensure statut matches DB enum
                String statutVal = blessure.getStatut();
                if (!Constants.STATUT_BLESSURE_ACTIVE_DB.equals(statutVal)
                        && !Constants.STATUT_BLESSURE_GUERIE_DB.equals(statutVal)) {
                    statutVal = Constants.STATUT_BLESSURE_ACTIVE_DB;
                }
                pstmt.setString(4, statutVal);
                if (blessure.getIdStaff() > 0) {
                    pstmt.setInt(5, blessure.getIdStaff());
                } else {
                    pstmt.setNull(5, java.sql.Types.INTEGER);
                }
                pstmt.setInt(6, blessure.getIdBles());

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Blessure mise à jour");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur mise à jour Blessure: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public void delete(int id) {
        String query = "DELETE FROM blessure WHERE id_bles = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Blessure supprimée");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur suppression Blessure: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    /**
     * Récupère les blessures actives
     */
    public List<Blessure> getBlessuresActives() {
        List<Blessure> blessures = new ArrayList<>();
        String query = "SELECT * FROM blessure WHERE statut = 'active' ORDER BY id_bles DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    blessures.add(mapRowToBlessure(rs));
                }
                LOGGER.info("✓ " + blessures.size() + " blessures actives trouvées");
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Blessures actives: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return blessures;
    }

    /**
     * Récupère les blessures d'un joueur
     */
    public List<Blessure> getBlessuresByJoueur(int idJoueur) {
        List<Blessure> blessures = new ArrayList<>();
        String query = "SELECT * FROM blessure WHERE id_joueur = ? ORDER BY id_bles DESC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idJoueur);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    blessures.add(mapRowToBlessure(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Blessures par joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return blessures;
    }

    private Blessure mapRowToBlessure(ResultSet rs) throws SQLException {
        int idBlessure = rs.getInt("id_bles");
        int idJoueur = rs.getInt("id_joueur");
        String type = rs.getString("type");
        java.sql.Timestamp sqlTimestamp = rs.getTimestamp("dateRetour");
        LocalDateTime dateRetour = sqlTimestamp != null ? sqlTimestamp.toLocalDateTime() : null;
        String statut = rs.getString("statut");
        int idStaff = rs.getInt("id_staff");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null
                ? rs.getTimestamp("dateCreation").toLocalDateTime()
                : LocalDateTime.now();

        return new Blessure(idBlessure, idJoueur, type, dateRetour, statut, idStaff, dateCreation);
    }
}
