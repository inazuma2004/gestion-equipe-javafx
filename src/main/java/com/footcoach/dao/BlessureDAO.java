package com.footcoach.dao;

import com.footcoach.models.Blessure;
import com.footcoach.models.Joueur;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des Blessures
 */
public class BlessureDAO implements IDAO<Blessure> {
    
    private DatabaseConnection dbConnection;
    private JoueurDAO joueurDAO;
    
    public BlessureDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.joueurDAO = new JoueurDAO();
    }
    
    @Override
    public void create(Blessure blessure) {
        String query = "INSERT INTO Blessures (idBlessure, idJoueur, type, zone, dateDebut, dateRetourEstimee, description, medecin, gravite, statut) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, blessure.getIdBlessure());
            pstmt.setString(2, blessure.getJoueur() != null ? blessure.getJoueur().getIdJoueur() : null);
            pstmt.setString(3, blessure.getType());
            pstmt.setString(4, blessure.getZone());
            pstmt.setDate(5, Date.valueOf(blessure.getDateDebut()));
            pstmt.setDate(6, Date.valueOf(blessure.getDateRetourEstimee()));
            pstmt.setString(7, blessure.getDescription());
            pstmt.setString(8, blessure.getMedecin());
            pstmt.setInt(9, blessure.getGravite());
            pstmt.setString(10, blessure.getStatut());
            
            pstmt.executeUpdate();
            System.out.println("✓ Blessure enregistrée");
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de l'enregistrement de la blessure");
            e.printStackTrace();
        }
    }
    
    @Override
    public Blessure getById(String id) {
        String query = "SELECT * FROM Blessures WHERE idBlessure = ?";
        Blessure blessure = null;
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                blessure = mapResultSetToBlessure(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return blessure;
    }
    
    @Override
    public List<Blessure> getAll() {
        String query = "SELECT * FROM Blessures ORDER BY dateDebut DESC";
        List<Blessure> blessures = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                blessures.add(mapResultSetToBlessure(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return blessures;
    }
    
    @Override
    public void update(Blessure blessure) {
        String query = "UPDATE Blessures SET type = ?, zone = ?, dateDebut = ?, dateRetourEstimee = ?, " +
                      "description = ?, medecin = ?, gravite = ?, statut = ? WHERE idBlessure = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, blessure.getType());
            pstmt.setString(2, blessure.getZone());
            pstmt.setDate(3, Date.valueOf(blessure.getDateDebut()));
            pstmt.setDate(4, Date.valueOf(blessure.getDateRetourEstimee()));
            pstmt.setString(5, blessure.getDescription());
            pstmt.setString(6, blessure.getMedecin());
            pstmt.setInt(7, blessure.getGravite());
            pstmt.setString(8, blessure.getStatut());
            pstmt.setString(9, blessure.getIdBlessure());
            
            pstmt.executeUpdate();
            System.out.println("✓ Blessure mise à jour");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void delete(String id) {
        String query = "DELETE FROM Blessures WHERE idBlessure = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            System.out.println("✓ Blessure supprimée");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Récupère les blessures actuelles (actives)
     */
    public List<Blessure> getBlessuresActuelles() {
        String query = "SELECT * FROM Blessures WHERE statut = 'Actuelle' ORDER BY dateDebut DESC";
        List<Blessure> blessures = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                blessures.add(mapResultSetToBlessure(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return blessures;
    }
    
    /**
     * Récupère les blessures d'un joueur
     */
    public List<Blessure> getBlessuresByJoueur(String idJoueur) {
        String query = "SELECT * FROM Blessures WHERE idJoueur = ? ORDER BY dateDebut DESC";
        List<Blessure> blessures = new ArrayList<>();
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, idJoueur);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                blessures.add(mapResultSetToBlessure(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return blessures;
    }
    
    /**
     * Méthode utilitaire pour mapper ResultSet vers Blessure
     */
    private Blessure mapResultSetToBlessure(ResultSet rs) throws SQLException {
        Blessure blessure = new Blessure();
        blessure.setIdBlessure(rs.getString("idBlessure"));
        
        String idJoueur = rs.getString("idJoueur");
        if (idJoueur != null) {
            Joueur joueur = joueurDAO.getById(idJoueur);
            blessure.setJoueur(joueur);
        }
        
        blessure.setType(rs.getString("type"));
        blessure.setZone(rs.getString("zone"));
        blessure.setDateDebut(rs.getDate("dateDebut").toLocalDate());
        blessure.setDateRetourEstimee(rs.getDate("dateRetourEstimee").toLocalDate());
        
        Date dateRetourReel = rs.getDate("dateRetourReel");
        if (dateRetourReel != null) {
            blessure.setDateRetourReel(dateRetourReel.toLocalDate());
        }
        
        blessure.setDescription(rs.getString("description"));
        blessure.setMedecin(rs.getString("medecin"));
        blessure.setGravite(rs.getInt("gravite"));
        blessure.setStatut(rs.getString("statut"));
        
        return blessure;
    }
}