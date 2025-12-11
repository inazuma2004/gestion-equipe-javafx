package com.footcoach.dao;

import com.footcoach.models.Coach;
import com.footcoach.models.Staff;
import com.footcoach.models.Personne;
import com.footcoach.utils.PasswordUtils;
import java.sql.*;

/**
 * DAO pour la gestion des Personnes (Coach et Staff)
 * Gère l'authentification et la récupération des utilisateurs
 */
public class PersonneDAO {
    
    private DatabaseConnection dbConnection;
    
    public PersonneDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Authentifie un utilisateur par email et mot de passe
     * Supporte à la fois les mots de passe en clair et les mots de passe hachés BCrypt
     */
    public Personne authentifier(String email, String motDePasse) {
        // Récupérer d'abord le coach avec cet email (sans vérifier le mot de passe)
        String queryCoach = "SELECT p.*, c.* FROM Personne p LEFT JOIN Coach c ON p.idPersonne = c.idPersonne WHERE p.email = ? AND p.role = 'COACH'";
        String queryStaff = "SELECT p.*, s.* FROM Personne p LEFT JOIN Staff s ON p.idPersonne = s.idPersonne WHERE p.email = ? AND p.role = 'STAFF'";
        
        Connection conn = null;
        try {
            conn = dbConnection.getConnection();
            
            if (conn == null || conn.isClosed()) {
                System.err.println("✗ Connexion à la base de données non disponible");
                throw new SQLException("La connexion à la base de données n'est pas établie");
            }
            
            // Essayer d'abord comme Coach
            try (PreparedStatement pstmt = conn.prepareStatement(queryCoach)) {
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String storedPassword = rs.getString("motDePasse");
                    System.out.println("✓ Coach trouvé avec email: " + email);
                    System.out.println("   Mot de passe stocké length: " + storedPassword.length());
                    
                    // Vérifier le mot de passe (support pour en clair ET hashé)
                    boolean passwordMatches = verifyPassword(motDePasse, storedPassword);
                    
                    if (passwordMatches) {
                        Coach coach = new Coach();
                        coach.setIdCoach(rs.getString("idCoach"));
                        coach.setNom(rs.getString("nom"));
                        coach.setPrenom(rs.getString("prenom"));
                        coach.setEmail(rs.getString("email"));
                        coach.setTelephone(rs.getString("telephone"));
                        // Utiliser anneesExperience depuis la table Coach
                        Integer experience = rs.getInt("anneesExperience");
                        if (experience != null && experience > 0) {
                            coach.setExperience(experience);
                        }
                        // Utiliser licenseCoach depuis la table Coach
                        String licence = rs.getString("licenseCoach");
                        if (licence != null) {
                            coach.setLicence(licence);
                        }
                        System.out.println("✓ Coach authentifié avec succès: " + coach.getNomComplet());
                        return coach;
                    } else {
                        System.out.println("✗ Mot de passe incorrect pour le coach: " + email);
                    }
                }
            }
            
            // Essayer comme Staff
            try (PreparedStatement pstmt = conn.prepareStatement(queryStaff)) {
                pstmt.setString(1, email);
                ResultSet rs = pstmt.executeQuery();
                
                if (rs.next()) {
                    String storedPassword = rs.getString("motDePasse");
                    System.out.println("✓ Staff trouvé avec email: " + email);
                    System.out.println("   Mot de passe stocké length: " + storedPassword.length());
                    
                    // Vérifier le mot de passe (support pour en clair ET hashé)
                    boolean passwordMatches = verifyPassword(motDePasse, storedPassword);
                    
                    if (passwordMatches) {
                        Staff staff = new Staff();
                        staff.setIdStaff(rs.getString("idStaff"));
                        staff.setNom(rs.getString("nom"));
                        staff.setPrenom(rs.getString("prenom"));
                        staff.setEmail(rs.getString("email"));
                        staff.setTelephone(rs.getString("telephone"));
                        staff.setRole(rs.getString("role"));
                        // Utiliser fonction depuis la table Staff
                        String fonction = rs.getString("fonction");
                        if (fonction != null) {
                            staff.setSpecialite(fonction);
                        }
                        System.out.println("✓ Staff authentifié avec succès: " + staff.getNomComplet());
                        return staff;
                    } else {
                        System.out.println("✗ Mot de passe incorrect pour le staff: " + email);
                    }
                }
            }
            
            System.out.println("✗ Aucun utilisateur trouvé avec cet email: " + email);
            return null;
            
        } catch (SQLException e) {
            System.err.println("✗ Erreur SQL lors de l'authentification: " + e.getMessage());
            System.err.println("Vérifiez que:");
            System.err.println("  - SQL Server est en cours d'exécution");
            System.err.println("  - La base 'FootCoachManager' existe");
            System.err.println("  - Les tables 'Coachs' et 'Staffs' existent");
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Vérifie le mot de passe - supporte en clair ET hashé BCrypt
     */
    private boolean verifyPassword(String plainPassword, String storedPassword) {
        // Cas 1: Mot de passe en clair (comparaison directe)
        if (plainPassword.equals(storedPassword)) {
            System.out.println("✓ Mot de passe vérifié en clair");
            return true;
        }
        
        // Cas 2: Mot de passe haché BCrypt (longueur 60 ou 42)
        if ((storedPassword.startsWith("$2a$") || storedPassword.startsWith("$2b$")) && 
            storedPassword.length() >= 60) {
            try {
                boolean matches = PasswordUtils.verifyPassword(plainPassword, storedPassword);
                if (matches) {
                    System.out.println("✓ Mot de passe vérifié avec BCrypt");
                }
                return matches;
            } catch (Exception e) {
                System.err.println("⚠ Erreur lors de la vérification BCrypt: " + e.getMessage());
                return false;
            }
        }
        
        return false;
    }
    
    /**
     * Récupère un coach par son ID
     */
    public Coach getCoachById(String id) {
        String query = "SELECT * FROM Coachs WHERE idCoach = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Coach coach = new Coach();
                coach.setIdCoach(rs.getString("idCoach"));
                coach.setNom(rs.getString("nom"));
                coach.setPrenom(rs.getString("prenom"));
                coach.setEmail(rs.getString("email"));
                coach.setTelephone(rs.getString("telephone"));
                coach.setExperience(rs.getInt("experience"));
                coach.setLicence(rs.getString("licence"));
                return coach;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Récupère un staff par son ID
     */
    public Staff getStaffById(String id) {
        String query = "SELECT * FROM Staffs WHERE idStaff = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Staff staff = new Staff();
                staff.setIdStaff(rs.getString("idStaff"));
                staff.setNom(rs.getString("nom"));
                staff.setPrenom(rs.getString("prenom"));
                staff.setEmail(rs.getString("email"));
                staff.setTelephone(rs.getString("telephone"));
                staff.setRole(rs.getString("role"));
                staff.setSpecialite(rs.getString("specialite"));
                return staff;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}