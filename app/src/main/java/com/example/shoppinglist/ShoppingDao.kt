package com.example.shoppinglist

import androidx.room.*

/**
 * Data Access Object pour les opérations sur la base de données
 * Définit toutes les requêtes SQL nécessaires
 */
@Dao
interface ShoppingDao {

    /**
     * Récupère tous les articles de la liste
     * @return Liste de tous les articles
     */
    @Query("SELECT * FROM shopping_items ORDER BY id DESC")
    suspend fun getAllItems(): List<ShoppingItem>

    /**
     * Insère un nouvel article
     * @param item Article à insérer
     */
    @Insert
    suspend fun insert(item: ShoppingItem)

    /**
     * Met à jour un article existant
     * @param item Article à mettre à jour
     */
    @Update
    suspend fun update(item: ShoppingItem)

    /**
     * Supprime un article
     * @param item Article à supprimer
     */
    @Delete
    suspend fun delete(item: ShoppingItem)

    /**
     * Supprime tous les articles
     */
    @Query("DELETE FROM shopping_items")
    suspend fun deleteAll()
}