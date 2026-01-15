package com.footcoach.dao;

import java.util.List;

/**
 * Interface générique pour tous les DAO
 * Définit les opérations CRUD de base
 */
public interface IDAO<T> {
    
    /**
     * Crée un nouvel objet dans la base de données
     */
    void create(T obj);
    
    /**
     * Récupère un objet par son ID (int)
     */
    T read(int id);
    
    /**
     * Récupère tous les objets
     */
    List<T> readAll();
    
    /**
     * Mettre à jour un objet
     */
    void update(T obj);
    
    /**
     * Supprime un objet par son ID (int)
     */
    void delete(int id);

}