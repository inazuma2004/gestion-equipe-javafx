package com.footcoach.dao;

import com.footcoach.models.Entrainement;
import com.footcoach.models.Joueur;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des Entraînements
 */
public class EntrainementDAO implements IDAO<Entrainement> {
    
    private DatabaseConnection dbConnection;
    private JoueurDAO joueurDAO;
    
    public EntrainementDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
        this.joueurDAO = new JoueurDAO();
    }
    
    @Override
    public void create(Entrainement entrainement) {
        String query = "INSERT INTO Entrainements (idEntrainement, date, heure, type, duree, lieu, description, statut) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, entrainement.getIdEntrainement());
            pstmt.setDate(2, Date.valueOf(entrainement.getDate()));
            pstmt.setTime(3, Time.valueOf(entrainement.getHeure()));
            pstmt.setString(4, entrainement.getType());
            pstmt.setInt(5, entrainement.getDuree());
            pstmt.setString(6, entrainement.getLieu());
            pstmt.setString(7, entrainement.getDescription());
            pstmt.setString(8, entrainement.getStatut());
            
            pstmt.executeUpdate();
            System.out.println("✓ Entraînement créé");
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la création de l'entraînement");
            e.printStackTrace();
        }
    }
    
    @Override
    public Entrainement getById(String id) {
        String query = "SELECT * FROM Entrainements WHERE idEntrainement = ?";
        Entrainement entrainement = null;
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                entrainement = mapResultSetToEntrainement(rs);
                // Charger les participants
                entrainement.setParticipants(getParticipants(id));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entrainement;
    }
    
    @Override
    public List<Entrainement> getAll() {
        String query = "SELECT * FROM Entrainements ORDER BY dateEntrainement DESC";
        List<Entrainement> entrainements = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                Entrainement e = mapResultSetToEntrainement(rs);
                e.setParticipants(getParticipants(e.getIdEntrainement()));
                entrainements.add(e);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return entrainements;
    }
    
    @Override
    public void update(Entrainement entrainement) {
        String query = "UPDATE Entrainements SET dateEntrainement = ?, heure = ?, type = ?, duree = ?, " +
                      "lieu = ?, theme = ? WHERE idEntrainement = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setDate(1, Date.valueOf(entrainement.getDate()));
            pstmt.setTime(2, Time.valueOf(entrainement.getHeure()));
            pstmt.setString(3, entrainement.getType());
            pstmt.setInt(4, entrainement.getDuree());
            pstmt.setString(5, entrainement.getLieu());
            pstmt.setString(6, entrainement.getDescription());
            pstmt.setString(7, entrainement.getStatut());
            pstmt.setString(8, entrainement.getIdEntrainement());
            
            pstmt.executeUpdate();
            System.out.println("✓ Entraînement mis à jour");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void delete(String id) {
        String queryDeleteParticipants = "DELETE FROM Entrainement_Joueurs WHERE idEntrainement = ?";
        String queryDelete = "DELETE FROM Entrainements WHERE idEntrainement = ?";
        
        try (PreparedStatement pstmt1 = dbConnection.getConnection().prepareStatement(queryDeleteParticipants)) {
            pstmt1.setString(1, id);
            pstmt1.executeUpdate();
            
            try (PreparedStatement pstmt2 = dbConnection.getConnection().prepareStatement(queryDelete)) {
                pstmt2.setString(1, id);
                pstmt2.executeUpdate();
                System.out.println("✓ Entraînement supprimé");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Ajoute un participant à un entraînement
     */
    public void ajouterParticipant(String idEntrainement, String idJoueur) {
        String query = "INSERT INTO Entrainement_Joueurs (idEntrainement, idJoueur) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, idEntrainement);
            pstmt.setString(2, idJoueur);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Récupère les participants d'un entraînement
     */
    public List<Joueur> getParticipants(String idEntrainement) {
        String query = "SELECT j.* FROM Joueurs j " +
                      "INNER JOIN Entrainement_Joueurs ej ON j.idJoueur = ej.idJoueur " +
                      "WHERE ej.idEntrainement = ?";
        List<Joueur> joueurs = new ArrayList<>();
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, idEntrainement);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Joueur joueur = joueurDAO.getById(rs.getString("idJoueur"));
                if (joueur != null) {
                    joueurs.add(joueur);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return joueurs;
    }
    
    /**
     * Méthode utilitaire pour mapper ResultSet vers Entrainement
     */
    private Entrainement mapResultSetToEntrainement(ResultSet rs) throws SQLException {
        Entrainement entrainement = new Entrainement();
        entrainement.setIdEntrainement(rs.getString("idEntrainement"));
        entrainement.setDate(rs.getDate("date").toLocalDate());
        entrainement.setHeure(rs.getTime("heure").toLocalTime());
        entrainement.setType(rs.getString("type"));
        entrainement.setDuree(rs.getInt("duree"));
        entrainement.setLieu(rs.getString("lieu"));
        entrainement.setDescription(rs.getString("description"));
        entrainement.setStatut(rs.getString("statut"));
        return entrainement;
    }
}