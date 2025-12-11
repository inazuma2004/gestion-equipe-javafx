package com.footcoach.dao;

import com.footcoach.models.Joueur;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des Joueurs
 * Implémente les opérations CRUD pour les joueurs
 */
public class JoueurDAO implements IDAO<Joueur> {
    
    private DatabaseConnection dbConnection;
    
    // ========== CONSTRUCTEUR ==========
    
    public JoueurDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    // ========== OPÉRATIONS CRUD ==========
    
    @Override
    public void create(Joueur joueur) {
        String query = "INSERT INTO Joueurs (idJoueur, nom, prenom, age, poste, numero, buts, passes, cartons, minutesJouees, forme, statut, dateNaissance) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, joueur.getIdJoueur());
            pstmt.setString(2, joueur.getNom());
            pstmt.setString(3, joueur.getPrenom());
            pstmt.setInt(4, joueur.getAge());
            pstmt.setString(5, joueur.getPoste());
            pstmt.setInt(6, joueur.getNumero());
            pstmt.setInt(7, joueur.getButs());
            pstmt.setInt(8, joueur.getPasses());
            pstmt.setInt(9, joueur.getCartons());
            pstmt.setInt(10, joueur.getMinutesJouees());
            pstmt.setDouble(11, joueur.getForme());
            pstmt.setString(12, joueur.getStatut());
            pstmt.setLong(13, joueur.getDateNaissance());
            
            pstmt.executeUpdate();
            System.out.println("✓ Joueur créé: " + joueur.getNomComplet());
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la création du joueur");
            e.printStackTrace();
        }
    }
    
    @Override
    public Joueur getById(String id) {
        String query = "SELECT * FROM Joueurs WHERE idJoueur = ?";
        Joueur joueur = null;
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                joueur = new Joueur();
                joueur.setIdJoueur(rs.getString("idJoueur"));
                joueur.setNom(rs.getString("nom"));
                joueur.setPrenom(rs.getString("prenom"));
                joueur.setAge(rs.getInt("age"));
                joueur.setPoste(rs.getString("poste"));
                joueur.setNumero(rs.getInt("numero"));
                joueur.setButs(rs.getInt("buts"));
                joueur.setPasses(rs.getInt("passes"));
                joueur.setCartons(rs.getInt("cartons"));
                joueur.setMinutesJouees(rs.getInt("minutesJouees"));
                joueur.setForme(rs.getDouble("forme"));
                joueur.setStatut(rs.getString("statut"));
                joueur.setDateNaissance(rs.getLong("dateNaissance"));
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération du joueur");
            e.printStackTrace();
        }
        return joueur;
    }
    
    @Override
    public List<Joueur> getAll() {
        String query = "SELECT * FROM Joueurs ORDER BY nom, prenom";
        List<Joueur> joueurs = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Joueur joueur = new Joueur();
                joueur.setIdJoueur(rs.getString("idJoueur"));
                joueur.setNom(rs.getString("nom"));
                joueur.setPrenom(rs.getString("prenom"));
                joueur.setAge(rs.getInt("age"));
                joueur.setPoste(rs.getString("poste"));
                joueur.setNumero(rs.getInt("numero"));
                joueur.setButs(rs.getInt("buts"));
                joueur.setPasses(rs.getInt("passes"));
                joueur.setCartons(rs.getInt("cartons"));
                joueur.setMinutesJouees(rs.getInt("minutesJouees"));
                joueur.setForme(rs.getDouble("forme"));
                joueur.setStatut(rs.getString("statut"));
                joueur.setDateNaissance(rs.getLong("dateNaissance"));
                
                joueurs.add(joueur);
            }
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la récupération des joueurs");
            e.printStackTrace();
        }
        return joueurs;
    }
    
    @Override
    public void update(Joueur joueur) {
        String query = "UPDATE Joueurs SET nom = ?, prenom = ?, age = ?, poste = ?, numero = ?, " +
                      "buts = ?, passes = ?, cartons = ?, minutesJouees = ?, forme = ?, statut = ? " +
                      "WHERE idJoueur = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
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
            pstmt.setString(11, joueur.getStatut());
            pstmt.setString(12, joueur.getIdJoueur());
            
            pstmt.executeUpdate();
            System.out.println("✓ Joueur mis à jour: " + joueur.getNomComplet());
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la mise à jour du joueur");
            e.printStackTrace();
        }
    }
    
    @Override
    public void delete(String id) {
        String query = "DELETE FROM Joueurs WHERE idJoueur = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            System.out.println("✓ Joueur supprimé");
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la suppression du joueur");
            e.printStackTrace();
        }
    }
    
    // ========== MÉTHODES SPÉCIFIQUES ==========
    
    /**
     * Récupère tous les joueurs disponibles (non blessés)
     */
    public List<Joueur> getJoueursDisponibles() {
        String query = "SELECT * FROM Joueurs WHERE statut = 'Disponible'";
        List<Joueur> joueurs = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Joueur joueur = new Joueur();
                joueur.setIdJoueur(rs.getString("idJoueur"));
                joueur.setNom(rs.getString("nom"));
                joueur.setPrenom(rs.getString("prenom"));
                joueur.setPoste(rs.getString("poste"));
                joueur.setNumero(rs.getInt("numero"));
                joueur.setForme(rs.getDouble("forme"));
                joueur.setStatut(rs.getString("statut"));
                joueurs.add(joueur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return joueurs;
    }
    
    /**
     * Récupère les joueurs par poste
     */
    public List<Joueur> getJoueursByPoste(String poste) {
        String query = "SELECT * FROM Joueurs WHERE poste = ? ORDER BY forme DESC";
        List<Joueur> joueurs = new ArrayList<>();
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, poste);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Joueur joueur = new Joueur();
                joueur.setIdJoueur(rs.getString("idJoueur"));
                joueur.setNom(rs.getString("nom"));
                joueur.setPrenom(rs.getString("prenom"));
                joueur.setPoste(rs.getString("poste"));
                joueur.setForme(rs.getDouble("forme"));
                joueurs.add(joueur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return joueurs;
    }
}