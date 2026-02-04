package com.example.shoppinglist

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room représentant un article de la liste de courses
 * @property id Identifiant unique auto-généré
 * @property name Nom de l'article
 * @property price Prix de l'article
 * @property isChecked Statut acheté/non acheté
 */
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val price: Double,
    val isChecked: Boolean = false
)