package com.footcoach.dao;

import com.footcoach.config.ConnectionPoolManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * Classe abstraite servant de base pour tous les DAOs
 * Fournit les méthodes communes et l'accès au pool de connexions
 * 
 * Pattern utilisé : Template Method Pattern + Dependency Injection
 */
public abstract class BaseDAO {
    
    protected static final Logger LOGGER = Logger.getLogger(BaseDAO.class.getName());
    protected final ConnectionPoolManager poolManager;
    
    /**
     * Constructeur initialisant l'accès au pool de connexions
     */
    public BaseDAO() {
        this.poolManager = ConnectionPoolManager.getInstance();
    }
    
    /**
     * Récupère une connexion du pool
     */
    protected Connection getConnection() throws InterruptedException {
        return poolManager.getConnection();
    }
    
    /**
     * Retourne une connexion au pool
     */
    protected void closeConnection(Connection connection) {
        poolManager.returnConnection(connection);
    }
    
    /**
     * Retourne une connexion et gère les rollbacks en cas d'erreur
     */
    protected void closeConnectionWithRollback(Connection connection) {
        if (connection != null) {
            try {
                connection.rollback();
                LOGGER.info("Rollback effectué");
            } catch (SQLException e) {
                LOGGER.warning("Erreur lors du rollback: " + e.getMessage());
            }
            poolManager.returnConnection(connection);
        }
    }
    
    /**
     * Affiche les statistiques du pool
     */
    protected void printPoolStats() {
        poolManager.printStatistics();
    }
}
