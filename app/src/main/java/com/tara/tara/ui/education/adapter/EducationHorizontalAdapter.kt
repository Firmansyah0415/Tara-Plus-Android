package com.tara.tara.ui.education.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.Education
import com.tara.tara.databinding.ItemEducationHorizontalBinding

class EducationHorizontalAdapter(
    private val onItemClick: (Education) -> Unit
) : ListAdapter<Education, EducationHorizontalAdapter.EducationViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EducationViewHolder {
        val binding = ItemEducationHorizontalBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EducationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EducationViewHolder, position: Int) {
        val education = getItem(position)
        holder.bind(education)
    }

    inner class EducationViewHolder(
        private val binding: ItemEducationHorizontalBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(education: Education) {
            binding.apply {
                tvTitle.text = education.title

                // Load YouTube thumbnail
                Glide.with(itemView.context)
                    .load(education.thumbnailUrl)
                    .placeholder(R.drawable.ic_edukasi)
                    .error(R.drawable.logo_tara_plush)
                    .into(ivThumbnail)

                itemView.setOnClickListener { onItemClick(education) }
            }
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Education>() {
            override fun areItemsTheSame(oldItem: Education, newItem: Education): Boolean {
                return oldItem.id == newItem.id
            }

            override fun areContentsTheSame(oldItem: Education, newItem: Education): Boolean {
                return oldItem == newItem
            }
        }
    }
}