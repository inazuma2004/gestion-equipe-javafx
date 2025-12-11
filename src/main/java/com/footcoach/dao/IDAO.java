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
     * Récupère un objet par son ID
     */
    T getById(String id);
    
    /**
     * Récupère tous les objets
     */
    List<T> getAll();
    
    /**
     * Mettre à jour un objet
     */
    void update(T obj);
    
    /**
     * Supprimer un objet par son ID
     */
    void delete(String id);
}