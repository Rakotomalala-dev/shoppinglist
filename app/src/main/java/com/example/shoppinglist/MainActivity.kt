package com.example.shoppinglist

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.shoppinglist.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

/**
 * Activité principale de l'application Liste de Courses
 * Gère l'affichage et l'interaction avec la liste des articles
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ShoppingAdapter
    private lateinit var database: ShoppingDatabase
    private var totalPrice = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialisation du View Binding pour accéder aux vues
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialisation de la base de données Room
        database = ShoppingDatabase.getDatabase(this)

        // Configuration du RecyclerView
        setupRecyclerView()

        // Configuration des listeners des boutons
        setupClickListeners()

        // Chargement des articles depuis la base de données
        loadItems()

        window.statusBarColor = ContextCompat.getColor(this, R.color.status_bar)
    }

    /**
     * Configure le RecyclerView avec son adapter et son layout manager
     */
    private fun setupRecyclerView() {
        adapter = ShoppingAdapter(
            onItemChecked = { item -> updateItemChecked(item) },
            onItemDeleted = { item -> deleteItem(item) }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    /**
     * Configure les listeners pour les boutons d'ajout
     */
    private fun setupClickListeners() {
        binding.buttonAdd.setOnClickListener {
            addItem()
        }
    }

    /**
     * Ajoute un nouvel article à la liste
     */
    private fun addItem() {
        val name = binding.editTextName.text.toString().trim()
        val priceText = binding.editTextPrice.text.toString().trim()

        // Validation des champs
        if (name.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un nom", Toast.LENGTH_SHORT).show()
            return
        }

        val price = priceText.toDoubleOrNull() ?: 0.0

        // Création d'un nouvel article
        val item = ShoppingItem(
            name = name,
            price = price,
            isChecked = false
        )

        // Insertion dans la base de données
        lifecycleScope.launch {
            database.shoppingDao().insert(item)
            loadItems() // Recharge la liste

            // Réinitialisation des champs de saisie
            binding.editTextName.text?.clear()
            binding.editTextPrice.text?.clear()
            binding.editTextName.requestFocus()

            Toast.makeText(
                this@MainActivity,
                "Article ajouté ✓",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Met à jour le statut "acheté" d'un article
     */
    private fun updateItemChecked(item: ShoppingItem) {
        lifecycleScope.launch {
            database.shoppingDao().update(item)
            loadItems() // Recharge pour mettre à jour le total
        }
    }

    /**
     * Supprime un article de la liste
     */
    private fun deleteItem(item: ShoppingItem) {
        lifecycleScope.launch {
            database.shoppingDao().delete(item)
            loadItems()
            Toast.makeText(
                this@MainActivity,
                "Article supprimé",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Charge tous les articles depuis la base de données
     * et met à jour l'affichage
     */
    private fun loadItems() {
        lifecycleScope.launch {
            val items = database.shoppingDao().getAllItems()
            adapter.submitList(items)

            // Calcul du prix total
            totalPrice = items.sumOf { it.price }
            binding.textViewTotal.text = String.format("%.2f Ar", totalPrice)

            // Calcul du prix des articles non achetés
            val remainingPrice = items.filter { !it.isChecked }.sumOf { it.price }
            binding.textViewRemaining.text = String.format("%.2f Ar", remainingPrice)
        }
    }
}