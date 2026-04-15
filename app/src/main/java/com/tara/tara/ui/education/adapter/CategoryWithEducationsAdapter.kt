package com.tara.tara.ui.education.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Education
import com.tara.tara.data.model.EducationCategory
import com.tara.tara.databinding.ItemCategoryWithEducationsBinding

class CategoryWithEducationsAdapter(
    private val onEducationClick: (Education) -> Unit,
    private val onSeeAllClick: (EducationCategory) -> Unit
) : ListAdapter<EducationCategory, CategoryWithEducationsAdapter.CategoryViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val binding = ItemCategoryWithEducationsBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return CategoryViewHolder(binding, parent.context)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = getItem(position)
        holder.bind(category)
    }

    inner class CategoryViewHolder(
        private val binding: ItemCategoryWithEducationsBinding,
        private val context: Context
    ) : RecyclerView.ViewHolder(binding.root) {

        private val horizontalAdapter = EducationHorizontalAdapter(onEducationClick)

        init {
            binding.rvEducationsHorizontal.apply {
                layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                adapter = horizontalAdapter
            }
        }

        fun bind(category: EducationCategory) {
            binding.apply {
                tvCategoryTitle.text = category.name // Gunakan 'name' bukan 'title'
                btnSeeAll.setOnClickListener { onSeeAllClick(category) }

                // Submit education posts to horizontal adapter
                horizontalAdapter.submitList(category.educationPosts)

                // Hide "Lihat Semua" button if no educations
                btnSeeAll.visibility = if (category.educationPosts.isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<EducationCategory>() {
            override fun areItemsTheSame(oldItem: EducationCategory, newItem: EducationCategory): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: EducationCategory, newItem: EducationCategory): Boolean {
                return oldItem == newItem
            }
        }
    }
}