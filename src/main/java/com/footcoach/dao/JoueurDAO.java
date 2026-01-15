package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.Joueur;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * DAO pour la gestion des Joueurs
 * Utilise le pool de connexions pour la gestion centralisée des connexions
 * 
 * Aligné avec la table joueur de la base de données
 */
public class JoueurDAO implements IDAO<Joueur> {

    private static final Logger LOGGER = Logger.getLogger(JoueurDAO.class.getName());
    private final ConnectionPoolManager poolManager;

    public JoueurDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
        ensureColumnsExist();
    }

    private void ensureColumnsExist() {
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (Statement stmt = conn.createStatement()) {
                // Attempt to add clean_sheets column
                try {
                    stmt.executeUpdate("ALTER TABLE joueur ADD COLUMN IF NOT EXISTS clean_sheets INT DEFAULT 0");
                } catch (SQLException e) {
                    LOGGER.warning(
                            "Migration warning (clean_sheets, safe to ignore if column exists): " + e.getMessage());
                }

                // Attempt to add saves column
                try {
                    stmt.executeUpdate("ALTER TABLE joueur ADD COLUMN IF NOT EXISTS saves INT DEFAULT 0");
                } catch (SQLException e) {
                    LOGGER.warning("Migration warning (saves, safe to ignore if column exists): " + e.getMessage());
                }

                // Attempt to add statut column
                try {
                    stmt.executeUpdate(
                            "ALTER TABLE joueur ADD COLUMN IF NOT EXISTS statut VARCHAR(50) DEFAULT 'Disponible'");
                } catch (SQLException e) {
                    LOGGER.warning("Migration warning (statut, safe to ignore if column exists): " + e.getMessage());
                }
            }
        } catch (Exception e) {
            LOGGER.severe("Erreur connectivité migration DB: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    // ========== MÉTHODES CRUD ==========

    @Override
    public void create(Joueur joueur) {
        String query = "INSERT INTO joueur (nom, prenom, age, poste, numero, buts, passes, cartons, minutesJouees, forme, clean_sheets, saves, statut) "
                +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, joueur.getNom());
                pstmt.setString(2, joueur.getPrenom());
                pstmt.setInt(3, joueur.getAge());
                pstmt.setString(4, joueur.getPoste());
                pstmt.setInt(5, joueur.getNumero());
                pstmt.setInt(6, joueur.getButs());
                pstmt.setInt(7, joueur.getPasses());
                pstmt.setInt(8, joueur.getCartons());
                pstmt.setInt(9, joueur.getMinutesJouees());

                pstmt.setDouble(10, joueur.getForme());
                pstmt.setInt(11, joueur.getCleanSheets());
                pstmt.setInt(12, joueur.getSaves());
                pstmt.setString(13, joueur.getStatut());

                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    joueur.setIdJoueur(rs.getInt(1));
                    LOGGER.info("✓ Joueur créé: " + joueur.getNomComplet() + " (ID: " + joueur.getIdJoueur() + ")");
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur création Joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public Joueur read(int id) {
        String query = "SELECT * FROM joueur WHERE id_joueur = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapRowToJoueur(rs);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }

    @Override
    public List<Joueur> readAll() {
        List<Joueur> joueurs = new ArrayList<>();
        String query = "SELECT * FROM joueur ORDER BY numero ASC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                while (rs.next()) {
                    joueurs.add(mapRowToJoueur(rs));
                }
                LOGGER.info("✓ " + joueurs.size() + " joueurs chargés");
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Joueurs: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return joueurs;
    }

    @Override
    public void update(Joueur joueur) {
        String query = "UPDATE joueur SET nom = ?, prenom = ?, age = ?, poste = ?, numero = ?, " +
                "buts = ?, passes = ?, cartons = ?, minutesJouees = ?, forme = ?, clean_sheets = ?, saves = ?, statut = ? "
                +
                "WHERE id_joueur = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            LOGGER.info("UPDATE Attempt for ID " + joueur.getIdJoueur()
                    + ": Buts=" + joueur.getButs()
                    + ", Passes=" + joueur.getPasses()
                    + ", CleanSheets=" + joueur.getCleanSheets()
                    + ", Saves=" + joueur.getSaves());

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, joueur.getNom());
                pstmt.setString(2, joueur.getPrenom());
                pstmt.setInt(3, joueur.getAge());
                pstmt.setString(4, joueur.getPoste());
                pstmt.setInt(5, joueur.getNumero());
                pstmt.setInt(6, joueur.getButs());
                pstmt.setInt(7, joueur.getPasses());
                pstmt.setInt(8, joueur.getCartons());
                pstmt.setInt(9, joueur.getMinutesJouees());
                pstmt.setDouble(10, joueur.getForme());
                pstmt.setInt(11, joueur.getCleanSheets());
                pstmt.setInt(12, joueur.getSaves());
                pstmt.setString(13, joueur.getStatut());
                pstmt.setInt(14, joueur.getIdJoueur());

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Joueur mis à jour avec succès: " + joueur.getNomComplet());
                } else {
                    LOGGER.warning("⚠ Aucun enregistrement mis à jour pour ID: " + joueur.getIdJoueur());
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur mise à jour Joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    @Override
    public void delete(int id) {
        String query = "DELETE FROM joueur WHERE id_joueur = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);

                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Joueur supprimé avec ID: " + id);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur suppression Joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }

    // ========== MÉTHODES MÉTIER ==========

    /**
     * Récupère les joueurs par poste
     */
    public List<Joueur> getJoueursByPoste(String poste) {
        List<Joueur> joueurs = new ArrayList<>();
        String query = "SELECT * FROM joueur WHERE poste = ? ORDER BY numero ASC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, poste);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    joueurs.add(mapRowToJoueur(rs));
                }
                LOGGER.info("✓ " + joueurs.size() + " joueurs trouvés au poste " + poste);
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Joueurs par poste: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return joueurs;
    }

    /**
     * Récupère un joueur par numéro
     */
    public Joueur getJoueurByNumero(int numero) {
        String query = "SELECT * FROM joueur WHERE numero = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, numero);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return mapRowToJoueur(rs);
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Joueur: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }

    /**
     * Obtient les statistiques des joueurs (ceux avec le plus de buts, passes,
     * etc.)
     */
    public List<Joueur> getTopJoueursByButs(int limit) {
        List<Joueur> joueurs = new ArrayList<>();
        String query = "SELECT * FROM joueur ORDER BY buts DESC LIMIT ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();

            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, limit);
                ResultSet rs = pstmt.executeQuery();

                while (rs.next()) {
                    joueurs.add(mapRowToJoueur(rs));
                }
            }

        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Top Joueurs: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return joueurs;
    }

    /**
     * Récupère les joueurs disponibles (ceux qui n'ont pas de blessure active)
     */
    public List<Joueur> getJoueursDisponibles() {
        List<Joueur> joueurs = new ArrayList<>();
        String query = "SELECT j.* FROM joueur j WHERE j.statut = 'Disponible' AND j.id_joueur NOT IN (SELECT id_joueur FROM blessure WHERE statut = 'active') ORDER BY numero ASC";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(query);
                    ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    joueurs.add(mapRowToJoueur(rs));
                }
            }
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Joueurs disponibles: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return joueurs;
    }

    // ========== MÉTHODES UTILITAIRES ==========

    /**
     * Mappe une ligne ResultSet à un Joueur
     */
    private Joueur mapRowToJoueur(ResultSet rs) throws SQLException {
        int idJoueur = rs.getInt("id_joueur");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        int age = rs.getInt("age");
        String poste = rs.getString("poste");
        int numero = rs.getInt("numero");
        int buts = rs.getInt("buts");
        int passes = rs.getInt("passes");
        int cartons = rs.getInt("cartons");
        int minutesJouees = rs.getInt("minutesJouees");
        double forme = rs.getDouble("forme");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null
                ? rs.getTimestamp("dateCreation").toLocalDateTime()
                : LocalDateTime.now();
        int cleanSheets = 0;
        int saves = 0;
        String statut = "Disponible";
        try {
            cleanSheets = rs.getInt("clean_sheets");
            saves = rs.getInt("saves");
            statut = rs.getString("statut");
            if (statut == null)
                statut = "Disponible";
        } catch (SQLException e) {
            // colonne pas encore existante ou erreur mineure
            LOGGER.warning("Colonnes clean_sheets/saves/statut non trouvées pour joueur " + idJoueur);
        }

        return new Joueur(idJoueur, nom, prenom, age, poste, numero, buts, passes,
                cartons, minutesJouees, forme, dateCreation, cleanSheets, saves, statut);
    }
}
