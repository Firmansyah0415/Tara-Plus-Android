package com.tara.tara.ui.education.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.Education
import com.tara.tara.databinding.ItemEducationListBinding

class EducationListAdapter(
    private val onItemClick: (Education) -> Unit
) : ListAdapter<Education, EducationListAdapter.EducationViewHolder>(EducationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EducationViewHolder {
        val binding = ItemEducationListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EducationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EducationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EducationViewHolder(
        private val binding: ItemEducationListBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(education: Education) {
            binding.apply {
                // Set education title
                tvEducationTitle.text = education.title

                // Load education thumbnail
                Glide.with(itemView.context)
                    .load(education.thumbnailUrl)
                    .placeholder(R.drawable.ic_edukasi)
                    .error(R.drawable.logo_tara_plush)
                    .centerCrop()
                    .into(ivEducation)

                // Set click listener
                root.setOnClickListener {
                    onItemClick(education)
                }
            }
        }
    }

    private class EducationDiffCallback : DiffUtil.ItemCallback<Education>() {
        override fun areItemsTheSame(oldItem: Education, newItem: Education): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Education, newItem: Education): Boolean {
            return oldItem == newItem
        }
    }
}