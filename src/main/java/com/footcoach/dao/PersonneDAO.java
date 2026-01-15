package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import com.footcoach.models.Coach;
import com.footcoach.models.Staff;
import com.footcoach.models.Personne;
import java.sql.*;
import java.time.LocalDateTime;
import com.footcoach.utils.PasswordUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * DAO pour la gestion des Personnes (Coach et Staff)
 * Utilise le pool de connexions pour la gestion centralisée des connexions
 * 
 * Aligné avec la structure de la base de données:
 * - Table personne (parente)
 * - Tables coach et staff (enfants)
 */
public class PersonneDAO implements IDAO<Personne> {
    
    private static final Logger LOGGER = Logger.getLogger(PersonneDAO.class.getName());
    private final ConnectionPoolManager poolManager;
    
    public PersonneDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }
    
    // ========== MÉTHODES CRUD ==========
    
    @Override
    public void create(Personne personne) {
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            if (personne instanceof Coach) {
                createCoach(conn, (Coach) personne);
            } else if (personne instanceof Staff) {
                createStaff(conn, (Staff) personne);
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }
    
    private void createCoach(Connection conn, Coach coach) {
        // La table `personne` (schema) contient: nom, prenom, email, telephone, dateCreation, type_personne
        // Ne pas tenter d'insérer des colonnes absentes comme username/password_hash/actif
        // Insert username and password_hash to match current DB schema (username NOT NULL, password_hash NOT NULL)
        String queryPersonne = "INSERT INTO personne (nom, prenom, email, telephone, username, password_hash, type_personne, actif) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'coach', ?)";
        String queryCoach = "INSERT INTO coach (id_coach, experience, licence) " +
                           "VALUES (?, ?, ?)";
        
        try {
            conn.setAutoCommit(false);
            
            // Insérer dans personne
                try (PreparedStatement pstmt = conn.prepareStatement(queryPersonne, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, coach.getNom());
                pstmt.setString(2, coach.getPrenom());
                pstmt.setString(3, coach.getEmail());
                pstmt.setString(4, coach.getTelephone());
                // username/password_hash/actif: prefer provided values else sensible defaults
                String username = coach.getUsername() != null ? coach.getUsername() : coach.getEmail();
                String pwHash = coach.getPasswordHash() != null ? coach.getPasswordHash() : PasswordUtils.hashPassword("changeme");
                boolean actif = coach.isActif();
                pstmt.setString(5, username);
                pstmt.setString(6, pwHash);
                pstmt.setBoolean(7, actif);
                pstmt.executeUpdate();
                
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int idPersonne = rs.getInt(1);
                    coach.setIdPersonne(idPersonne);
                    
                    // Insérer dans coach
                    try (PreparedStatement pstmtCoach = conn.prepareStatement(queryCoach)) {
                        pstmtCoach.setInt(1, idPersonne);
                        pstmtCoach.setInt(2, coach.getExperience());
                        pstmtCoach.setString(3, coach.getLicence());
                        pstmtCoach.executeUpdate();
                        
                        conn.commit();
                        LOGGER.info("✓ Coach créé avec succès: " + coach.getNomComplet());
                    }
                }
            }
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                LOGGER.severe("✗ Erreur lors du rollback: " + rollbackEx.getMessage());
            }
            LOGGER.severe("✗ Erreur création Coach: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                LOGGER.warning("⚠ Erreur setAutoCommit: " + e.getMessage());
            }
        }
    }
    
    private void createStaff(Connection conn, Staff staff) {
        // Aligné avec le schema: insérer uniquement les colonnes existantes
        // Insert username and password_hash to match current DB schema
        String queryPersonne = "INSERT INTO personne (nom, prenom, email, telephone, username, password_hash, type_personne, actif) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'staff', ?)";
        String queryStaff = "INSERT INTO staff (id_staff, role) VALUES (?, ?)";
        
        try {
            conn.setAutoCommit(false);
            
            // Insérer dans personne
                try (PreparedStatement pstmt = conn.prepareStatement(queryPersonne, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, staff.getNom());
                pstmt.setString(2, staff.getPrenom());
                pstmt.setString(3, staff.getEmail());
                pstmt.setString(4, staff.getTelephone());
                String username = staff.getUsername() != null ? staff.getUsername() : staff.getEmail();
                String pwHash = staff.getPasswordHash() != null ? staff.getPasswordHash() : PasswordUtils.hashPassword("changeme");
                boolean actif = staff.isActif();
                pstmt.setString(5, username);
                pstmt.setString(6, pwHash);
                pstmt.setBoolean(7, actif);
                pstmt.executeUpdate();
                
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int idPersonne = rs.getInt(1);
                    staff.setIdPersonne(idPersonne);
                    
                    // Insérer dans staff
                    try (PreparedStatement pstmtStaff = conn.prepareStatement(queryStaff)) {
                        pstmtStaff.setInt(1, idPersonne);
                        pstmtStaff.setString(2, staff.getRole());
                        pstmtStaff.executeUpdate();
                        
                        conn.commit();
                        LOGGER.info("✓ Staff créé avec succès: " + staff.getNomComplet());
                    }
                }
            }
            
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                LOGGER.severe("✗ Erreur lors du rollback: " + rollbackEx.getMessage());
            }
            LOGGER.severe("✗ Erreur création Staff: " + e.getMessage());
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException e) {
                LOGGER.warning("⚠ Erreur setAutoCommit: " + e.getMessage());
            }
        }
    }
    
    @Override
    public Personne read(int id) {
        String query = "SELECT p.*, c.experience, c.licence FROM personne p " +
                      "LEFT JOIN coach c ON p.id_personne = c.id_coach " +
                      "WHERE p.id_personne = ?";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return mapRowToPersonne(rs);
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Personne: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return null;
    }
    
    @Override
    public List<Personne> readAll() {
        List<Personne> personnes = new ArrayList<>();
        String query = "SELECT p.*, c.experience, c.licence FROM personne p " +
                      "LEFT JOIN coach c ON p.id_personne = c.id_coach";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                while (rs.next()) {
                    personnes.add(mapRowToPersonne(rs));
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Personnes: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return personnes;
    }
    
    @Override
    public void update(Personne personne) {
        String query = "UPDATE personne SET nom = ?, prenom = ?, email = ?, telephone = ? " +
                      "WHERE id_personne = ?";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, personne.getNom());
                pstmt.setString(2, personne.getPrenom());
                pstmt.setString(3, personne.getEmail());
                pstmt.setString(4, personne.getTelephone());
                pstmt.setInt(5, personne.getIdPersonne());
                
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Personne mise à jour: " + personne.getNomComplet());
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur mise à jour Personne: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }
    
    @Override
    public void delete(int id) {
        String query = "DELETE FROM personne WHERE id_personne = ?";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, id);
                
                int rowsAffected = pstmt.executeUpdate();
                if (rowsAffected > 0) {
                    LOGGER.info("✓ Personne supprimée avec ID: " + id);
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur suppression Personne: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
    }
    
    // ========== MÉTHODES MÉTIER ==========
    
    /**
     * Récupère un Coach par son ID
     */
    public Coach getCoachById(int idCoach) {
        String query = "SELECT p.*, c.experience, c.licence FROM personne p " +
                      "INNER JOIN coach c ON p.id_personne = c.id_coach " +
                      "WHERE c.id_coach = ?";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idCoach);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return mapRowToCoach(rs);
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Coach: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return null;
    }
    
    /**
     * Récupère tous les Coachs
     */
    public List<Coach> getAllCoachs() {
        List<Coach> coachs = new ArrayList<>();
        String query = "SELECT p.*, c.experience, c.licence FROM personne p " +
                      "INNER JOIN coach c ON p.id_personne = c.id_coach";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                while (rs.next()) {
                    coachs.add(mapRowToCoach(rs));
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Coachs: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return coachs;
    }
    
    /**
     * Récupère un Staff par son ID
     */
    public Staff getStaffById(int idStaff) {
        String query = "SELECT p.*, s.role FROM personne p " +
                      "INNER JOIN staff s ON p.id_personne = s.id_staff " +
                      "WHERE s.id_staff = ?";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setInt(1, idStaff);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    return mapRowToStaff(rs);
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Staff: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return null;
    }
    
    /**
     * Récupère tous les Staffs
     */
    public List<Staff> getAllStaffs() {
        List<Staff> staffs = new ArrayList<>();
        String query = "SELECT p.*, s.role FROM personne p " +
                      "INNER JOIN staff s ON p.id_personne = s.id_staff";
        
        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(query)) {
                
                while (rs.next()) {
                    staffs.add(mapRowToStaff(rs));
                }
            }
            
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur lecture Staffs: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }
        
        return staffs;
    }

    /**
     * Met à jour un Coach (personne + coach)
     */
    public void updateCoach(Coach coach) {
        String queryPersonne = "UPDATE personne SET nom = ?, prenom = ?, email = ?, telephone = ?, username = ?, password_hash = ?, actif = ? WHERE id_personne = ?";
        String queryCoach = "UPDATE coach SET experience = ?, licence = ? WHERE id_coach = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            conn.setAutoCommit(false);

            // Récupérer hash existant si nécessaire
            String pwHash = coach.getPasswordHash();
            if (pwHash == null || pwHash.isEmpty()) {
                Personne existing = read(coach.getIdPersonne());
                if (existing != null) pwHash = existing.getPasswordHash();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(queryPersonne)) {
                pstmt.setString(1, coach.getNom());
                pstmt.setString(2, coach.getPrenom());
                pstmt.setString(3, coach.getEmail());
                pstmt.setString(4, coach.getTelephone());
                pstmt.setString(5, coach.getUsername());
                pstmt.setString(6, pwHash);
                pstmt.setBoolean(7, coach.isActif());
                pstmt.setInt(8, coach.getIdPersonne());
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmtC = conn.prepareStatement(queryCoach)) {
                pstmtC.setInt(1, coach.getExperience());
                pstmtC.setString(2, coach.getLicence());
                pstmtC.setInt(3, coach.getIdPersonne());
                pstmtC.executeUpdate();
            }

            conn.commit();
            LOGGER.info("✓ Coach mis à jour: " + coach.getNomComplet());
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                LOGGER.severe("✗ Erreur rollback updateCoach: " + ex.getMessage());
            }
            LOGGER.severe("✗ Erreur updateCoach: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                LOGGER.warning("⚠ Erreur setAutoCommit: " + e.getMessage());
            }
            if (conn != null) poolManager.returnConnection(conn);
        }
    }

    /**
     * Met à jour un Staff (personne + staff)
     */
    public void updateStaff(Staff staff) {
        String queryPersonne = "UPDATE personne SET nom = ?, prenom = ?, email = ?, telephone = ?, username = ?, password_hash = ?, actif = ? WHERE id_personne = ?";
        String queryStaff = "UPDATE staff SET role = ? WHERE id_staff = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            conn.setAutoCommit(false);

            String pwHash = staff.getPasswordHash();
            if (pwHash == null || pwHash.isEmpty()) {
                Personne existing = read(staff.getIdPersonne());
                if (existing != null) pwHash = existing.getPasswordHash();
            }

            try (PreparedStatement pstmt = conn.prepareStatement(queryPersonne)) {
                pstmt.setString(1, staff.getNom());
                pstmt.setString(2, staff.getPrenom());
                pstmt.setString(3, staff.getEmail());
                pstmt.setString(4, staff.getTelephone());
                pstmt.setString(5, staff.getUsername());
                pstmt.setString(6, pwHash);
                pstmt.setBoolean(7, staff.isActif());
                pstmt.setInt(8, staff.getIdPersonne());
                pstmt.executeUpdate();
            }

            try (PreparedStatement pstmtS = conn.prepareStatement(queryStaff)) {
                pstmtS.setString(1, staff.getRole());
                pstmtS.setInt(2, staff.getIdPersonne());
                pstmtS.executeUpdate();
            }

            conn.commit();
            LOGGER.info("✓ Staff mis à jour: " + staff.getNomComplet());
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            try {
                if (conn != null) conn.rollback();
            } catch (SQLException ex) {
                LOGGER.severe("✗ Erreur rollback updateStaff: " + ex.getMessage());
            }
            LOGGER.severe("✗ Erreur updateStaff: " + e.getMessage());
        } finally {
            try {
                if (conn != null) conn.setAutoCommit(true);
            } catch (SQLException e) {
                LOGGER.warning("⚠ Erreur setAutoCommit: " + e.getMessage());
            }
            if (conn != null) poolManager.returnConnection(conn);
        }
    }

    /**
     * Authentifie un utilisateur par email et mot de passe.
     * Note: la nouvelle base ne stocke pas de mot de passe dans la table `personne`.
     * Pour compatibilité, on retourne la `Personne` trouvée par email si elle existe.
     */
    public Personne authentifier(String email, String motDePasse) {
        String query = "SELECT p.*, c.experience, c.licence, s.role FROM personne p " +
                       "LEFT JOIN coach c ON p.id_personne = c.id_coach " +
                       "LEFT JOIN staff s ON p.id_personne = s.id_staff " +
                       "WHERE p.email = ?";

        Connection conn = null;
        try {
            conn = poolManager.getConnection();
            try (PreparedStatement pstmt = conn.prepareStatement(query)) {
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    String storedHash = null;
                    try {
                        storedHash = rs.getString("password_hash");
                    } catch (SQLException ignore) {
                    }
                    boolean actif = true;
                    try {
                        actif = rs.getBoolean("actif");
                    } catch (SQLException ignore) {
                    }

                    if (!actif) {
                        LOGGER.warning("✗ Compte inactif pour email: " + email);
                        return null;
                    }

                    if (storedHash == null || storedHash.isEmpty()) {
                        LOGGER.warning("✗ Aucun mot de passe stocké pour: " + email);
                        return null;
                    }

                    // Vérifier le mot de passe
                    if (PasswordUtils.verifyPassword(motDePasse, storedHash)) {
                        Personne p = mapRowToPersonne(rs);
                        if (p != null) {
                            // Propager les champs d'authentification
                            try {
                                String username = rs.getString("username");
                                p.setUsername(username);
                            } catch (SQLException ignore) {}
                            p.setPasswordHash(storedHash);
                            p.setActif(actif);
                        }
                        return p;
                    } else {
                        LOGGER.info("✗ Échec vérification mot de passe pour: " + email);
                        return null;
                    }
                }
            }
        } catch (InterruptedException e) {
            LOGGER.severe("✗ Erreur d'accès au pool: " + e.getMessage());
            Thread.currentThread().interrupt();
        } catch (SQLException e) {
            LOGGER.severe("✗ Erreur authentification: " + e.getMessage());
        } finally {
            if (conn != null) {
                poolManager.returnConnection(conn);
            }
        }

        return null;
    }
    
    // ========== MÉTHODES UTILITAIRES ==========
    
    /**
     * Mappe une ligne ResultSet à une Personne (Coach ou Staff)
     */
    private Personne mapRowToPersonne(ResultSet rs) throws SQLException {
        String typePersonne = rs.getString("type_personne");
        // Les détails spécifiques sont mappés par mapRowToCoach/mapRowToStaff
        
        if ("coach".equals(typePersonne)) {
            return mapRowToCoach(rs);
        } else if ("staff".equals(typePersonne)) {
            return mapRowToStaff(rs);
        } else if ("admin".equals(typePersonne)) {
            return mapRowToAdmin(rs);
        }
        
        return null;
    }
    
    /**
     * Mappe une ligne ResultSet à un Coach
     */
    private Coach mapRowToCoach(ResultSet rs) throws SQLException {
        int idPersonne = rs.getInt("id_personne");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String telephone = rs.getString("telephone");
        int experience = rs.getInt("experience");
        String licence = rs.getString("licence");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null ?
                rs.getTimestamp("dateCreation").toLocalDateTime() : LocalDateTime.now();
        
        Coach c = new Coach(idPersonne, nom, prenom, email, telephone, experience, licence, dateCreation);
        try {
            String username = rs.getString("username");
            String pw = rs.getString("password_hash");
            boolean actif = rs.getBoolean("actif");
            c.setUsername(username);
            c.setPasswordHash(pw);
            c.setActif(actif);
        } catch (SQLException ignore) {
        }
        return c;
    }
    
    /**
     * Mappe une ligne ResultSet à un Staff
     */
    private Staff mapRowToStaff(ResultSet rs) throws SQLException {
        int idPersonne = rs.getInt("id_personne");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String telephone = rs.getString("telephone");
        String role = rs.getString("role");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null ?
                rs.getTimestamp("dateCreation").toLocalDateTime() : LocalDateTime.now();
        
        Staff s = new Staff(idPersonne, nom, prenom, email, telephone, role, dateCreation);
        try {
            String username = rs.getString("username");
            String pw = rs.getString("password_hash");
            boolean actif = rs.getBoolean("actif");
            s.setUsername(username);
            s.setPasswordHash(pw);
            s.setActif(actif);
        } catch (SQLException ignore) {
        }
        return s;
    }

    /**
     * Mappe une ligne ResultSet à un Admin (pas de table admin séparée)
     */
    private com.footcoach.models.Admin mapRowToAdmin(ResultSet rs) throws SQLException {
        int idPersonne = rs.getInt("id_personne");
        String nom = rs.getString("nom");
        String prenom = rs.getString("prenom");
        String email = rs.getString("email");
        String telephone = rs.getString("telephone");
        LocalDateTime dateCreation = rs.getTimestamp("dateCreation") != null ?
                rs.getTimestamp("dateCreation").toLocalDateTime() : LocalDateTime.now();

        com.footcoach.models.Admin a = new com.footcoach.models.Admin(idPersonne, nom, prenom, email, telephone, dateCreation);
        try {
            String username = rs.getString("username");
            String pw = rs.getString("password_hash");
            boolean actif = rs.getBoolean("actif");
            a.setUsername(username);
            a.setPasswordHash(pw);
            a.setActif(actif);
        } catch (SQLException ignore) {
        }
        return a;
    }
}
