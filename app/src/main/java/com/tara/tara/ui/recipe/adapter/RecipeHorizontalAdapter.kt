package com.tara.tara.ui.recipe.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.Recipe
import com.tara.tara.databinding.ItemRecipeHorizontalBinding

class RecipeHorizontalAdapter(private val onItemClick: (Recipe) -> Unit) :
    ListAdapter<Recipe, RecipeHorizontalAdapter.RecipeViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeHorizontalBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        val recipe = getItem(position)
        holder.bind(recipe)
    }

    inner class RecipeViewHolder(private val binding: ItemRecipeHorizontalBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(recipe: Recipe) {
            binding.tvRecipeTitle.text = recipe.title

            Glide.with(itemView.context)
                .load(recipe.image)
                .placeholder(R.drawable.ic_resep)
                .error(R.drawable.logo_tara_plush)
                .into(binding.ivRecipe)

            itemView.setOnClickListener { onItemClick(recipe) }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Recipe>() {
            override fun areItemsTheSame(oldItem: Recipe, newItem: Recipe): Boolean {
                return oldItem.id == newItem.id
            }
            override fun areContentsTheSame(oldItem: Recipe, newItem: Recipe): Boolean {
                return oldItem == newItem
            }
        }
    }
}