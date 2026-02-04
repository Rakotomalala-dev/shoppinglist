package com.example.shoppinglist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.shoppinglist.databinding.ItemShoppingBinding

/**
 * Adapter pour afficher la liste des articles dans le RecyclerView
 * Utilise DiffUtil pour des mises à jour efficaces
 */
class ShoppingAdapter(
    private val onItemChecked: (ShoppingItem) -> Unit,
    private val onItemDeleted: (ShoppingItem) -> Unit
) : ListAdapter<ShoppingItem, ShoppingAdapter.ShoppingViewHolder>(ShoppingDiffCallback()) {

    /**
     * Crée un nouveau ViewHolder
     */
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ShoppingViewHolder {
        val binding = ItemShoppingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ShoppingViewHolder(binding)
    }

    /**
     * Lie les données à un ViewHolder
     */
    override fun onBindViewHolder(holder: ShoppingViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * ViewHolder pour chaque article de la liste
     */
    inner class ShoppingViewHolder(
        private val binding: ItemShoppingBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: ShoppingItem) {
            binding.apply {
                // Affichage du nom et du prix
                textViewItemName.text = item.name
                textViewItemPrice.text = String.format("%.2f Ar", item.price)

                // État de la checkbox
                checkBoxItem.isChecked = item.isChecked

                // Style visuel selon le statut
                updateItemStyle(item.isChecked)

                // Listener pour la checkbox
                checkBoxItem.setOnCheckedChangeListener { _, isChecked ->
                    val updatedItem = item.copy(isChecked = isChecked)
                    onItemChecked(updatedItem)
                }

                // Listener pour le bouton supprimer
                buttonDelete.setOnClickListener {
                    onItemDeleted(item)
                }
            }
        }

        /**
         * Met à jour le style visuel de l'article selon son statut
         * @param isChecked true si l'article est acheté
         */
        private fun updateItemStyle(isChecked: Boolean) {
            binding.apply {
                if (isChecked) {
                    // Style pour article acheté : texte barré et couleur grise
                    textViewItemName.paintFlags =
                        textViewItemName.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                    textViewItemPrice.paintFlags =
                        textViewItemPrice.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG

                    val grayColor = ContextCompat.getColor(
                        itemView.context,
                        android.R.color.darker_gray
                    )
                    textViewItemName.setTextColor(grayColor)
                    textViewItemPrice.setTextColor(grayColor)

                    cardView.alpha = 0.6f
                } else {
                    // Style normal pour article non acheté
                    textViewItemName.paintFlags =
                        textViewItemName.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                    textViewItemPrice.paintFlags =
                        textViewItemPrice.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()

                    val blackColor = ContextCompat.getColor(
                        itemView.context,
                        android.R.color.black
                    )
                    textViewItemName.setTextColor(blackColor)
                    textViewItemPrice.setTextColor(blackColor)

                    cardView.alpha = 1.0f
                }
            }
        }
    }

    /**
     * DiffUtil pour comparer les articles et optimiser les mises à jour
     */
    class ShoppingDiffCallback : DiffUtil.ItemCallback<ShoppingItem>() {
        override fun areItemsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: ShoppingItem, newItem: ShoppingItem): Boolean {
            return oldItem == newItem
        }
    }
}