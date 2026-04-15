package com.tara.tara.ui.education.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.Education
import com.tara.tara.databinding.ItemEducationCardSmallBinding

class EducationHomeAdapter(
    private val onItemClick: (Education) -> Unit
) : ListAdapter<Education, EducationHomeAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(private val binding: ItemEducationCardSmallBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Education) {
            binding.tvTitle.text = item.title

            // Gunakan variabel yang baru kita tambahkan tadi
            binding.tvCategoryLabel.text = item.parentCategoryName ?: "Info"

            // Load Thumbnail langsung dari property model (Logic regex sudah ada di model)
            Glide.with(itemView.context)
                .load(item.thumbnailUrl)
                .placeholder(R.color.gray_light) // Pastikan ada color resource ini atau ganti
                .error(R.drawable.logo_tara_plush)
                .into(binding.ivThumbnail)

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEducationCardSmallBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<Education>() {
        override fun areItemsTheSame(oldItem: Education, newItem: Education): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Education, newItem: Education): Boolean {
            return oldItem == newItem
        }
    }
}