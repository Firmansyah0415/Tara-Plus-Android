package com.tara.tara.ui.recipe.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Recipe
import com.tara.tara.data.model.RecipeCategory
import com.tara.tara.databinding.ItemCategoryWithRecipesBinding

class CategoryWithRecipesAdapter(
    private val onRecipeClick: (Recipe) -> Unit,
    private val onSeeAllClick: (RecipeCategory) -> Unit
) : ListAdapter<RecipeCategory, CategoryWithRecipesAdapter.CategoryViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryWithRecipesBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CategoryViewHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = getItem(position)
        holder.bind(category)
    }

    inner class CategoryViewHolder(
        private val binding: ItemCategoryWithRecipesBinding,
        private val context: Context
    ) : RecyclerView.ViewHolder(binding.root) {

        private val horizontalAdapter = RecipeHorizontalAdapter(onRecipeClick)

        init {
            binding.rvRecipesHorizontal.apply {
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = horizontalAdapter
            }
        }

        // Method bind menjadi lebih sederhana
        fun bind(category: RecipeCategory) {
            binding.tvCategoryTitle.text = category.name
            binding.btnSeeAll.setOnClickListener { onSeeAllClick(category) }

            // Langsung ambil resep dari objek kategori
            horizontalAdapter.submitList(category.recipes)
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<RecipeCategory>() {
            override fun areItemsTheSame(oldItem: RecipeCategory, newItem: RecipeCategory): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: RecipeCategory, newItem: RecipeCategory): Boolean {
                return oldItem == newItem
            }
        }
    }
}