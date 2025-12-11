package com.footcoach.dao;

import com.footcoach.models.Match;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des Matchs
 */
public class MatchDAO implements IDAO<Match> {
    
    private DatabaseConnection dbConnection;
    
    public MatchDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    @Override
    public void create(Match match) {
        String query = "INSERT INTO Matchs (idMatch, date, heure, adversaire, scoreEquipe, scoreAdversaire, statut, lieu) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, match.getIdMatch());
            pstmt.setDate(2, Date.valueOf(match.getDate()));
            pstmt.setTime(3, Time.valueOf(match.getHeure()));
            pstmt.setString(4, match.getAdversaire());
            pstmt.setInt(5, match.getScoreEquipe());
            pstmt.setInt(6, match.getScoreAdversaire());
            pstmt.setString(7, match.getStatut());
            pstmt.setString(8, match.getLieu());
            
            pstmt.executeUpdate();
            System.out.println("✓ Match créé: " + match.getAdversaire());
        } catch (SQLException e) {
            System.err.println("✗ Erreur lors de la création du match");
            e.printStackTrace();
        }
    }
    
    @Override
    public Match getById(String id) {
        String query = "SELECT * FROM Matchs WHERE idMatch = ?";
        Match match = null;
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                match = mapResultSetToMatch(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return match;
    }
    
    @Override
    public List<Match> getAll() {
        String query = "SELECT * FROM Matchs ORDER BY dateMatch DESC";
        List<Match> matchs = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                matchs.add(mapResultSetToMatch(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matchs;
    }
    
    @Override
    public void update(Match match) {
        String query = "UPDATE Matchs SET dateMatch = ?, heure = ?, adversaire = ?, buts_pour = ?, " +
                      "buts_contre = ?, statut = ?, lieu = ? WHERE idMatch = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setDate(1, Date.valueOf(match.getDate()));
            pstmt.setTime(2, Time.valueOf(match.getHeure()));
            pstmt.setString(3, match.getAdversaire());
            pstmt.setInt(4, match.getScoreEquipe());
            pstmt.setInt(5, match.getScoreAdversaire());
            pstmt.setString(6, match.getStatut());
            pstmt.setString(7, match.getLieu());
            pstmt.setString(8, match.getIdMatch());
            
            pstmt.executeUpdate();
            System.out.println("✓ Match mis à jour");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    @Override
    public void delete(String id) {
        String query = "DELETE FROM Matchs WHERE idMatch = ?";
        
        try (PreparedStatement pstmt = dbConnection.getConnection().prepareStatement(query)) {
            pstmt.setString(1, id);
            pstmt.executeUpdate();
            System.out.println("✓ Match supprimé");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Récupère les matchs prévus
     */
    public List<Match> getMatchsPrevus() {
        String query = "SELECT * FROM Matchs WHERE statut = 'Prévu' ORDER BY dateMatch ASC";
        List<Match> matchs = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                matchs.add(mapResultSetToMatch(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matchs;
    }
    
    /**
     * Récupère les matchs terminés
     */
    public List<Match> getMatchsTermines() {
        String query = "SELECT * FROM Matchs WHERE statut = 'Terminé' ORDER BY dateMatch DESC";
        List<Match> matchs = new ArrayList<>();
        
        try (Statement stmt = dbConnection.getConnection().createStatement()) {
            ResultSet rs = stmt.executeQuery(query);
            
            while (rs.next()) {
                matchs.add(mapResultSetToMatch(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return matchs;
    }
    
    /**
     * Méthode utilitaire pour mapper ResultSet vers Match
     */
    private Match mapResultSetToMatch(ResultSet rs) throws SQLException {
        Match match = new Match();
        match.setIdMatch(rs.getString("idMatch"));
        match.setDate(rs.getDate("date").toLocalDate());
        match.setHeure(rs.getTime("heure").toLocalTime());
        match.setAdversaire(rs.getString("adversaire"));
        match.setScoreEquipe(rs.getInt("scoreEquipe"));
        match.setScoreAdversaire(rs.getInt("scoreAdversaire"));
        match.setStatut(rs.getString("statut"));
        match.setLieu(rs.getString("lieu"));
        return match;
    }
}