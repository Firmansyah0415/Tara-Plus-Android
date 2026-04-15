package com.tara.tara.ui.bmi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.local.BmiHistory
import com.tara.tara.databinding.ItemBmiHistoryBinding

class BmiHistoryAdapter(
    private val onDeleteClick: (BmiHistory) -> Unit
) : ListAdapter<BmiHistory, BmiHistoryAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemBmiHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Kirim 'onDeleteClick' dari Adapter ke ViewHolder di sini
        holder.bind(getItem(position), onDeleteClick)
    }

    class ViewHolder(private val binding: ItemBmiHistoryBinding) : RecyclerView.ViewHolder(binding.root) {

        // PERBAIKAN: Tambahkan parameter 'onDeleteClick' di fungsi bind
        fun bind(item: BmiHistory, onDeleteClick: (BmiHistory) -> Unit) {
            binding.tvDate.text = item.date
            binding.tvName.text = item.name
            binding.tvBmiValue.text = String.format("%.1f", item.bmi)
            binding.tvStatus.text = item.status

            val genderStr = if (item.gender == "M") "Pria" else "Wanita"
            binding.tvDetails.text = "$genderStr • ${item.age} Th\n${item.height.toInt()} cm • ${item.weight.toInt()} kg"

            // Logika Warna
            val colorRes = when {
                item.status.contains("Kurang") || item.status.contains("Kurus") -> android.R.color.holo_orange_light
                item.status.contains("Normal") || item.status.contains("Sehat") -> android.R.color.holo_green_dark
                else -> android.R.color.holo_red_dark
            }

            val color = ContextCompat.getColor(binding.root.context, colorRes)
            binding.viewIndicator.setBackgroundColor(color)
            binding.tvBmiValue.setTextColor(color)
            binding.tvStatus.setTextColor(color)

            // Setup tombol delete
            binding.btnDelete.setOnClickListener {
                onDeleteClick(item) // Sekarang ini valid karena diambil dari parameter fungsi bind
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<BmiHistory>() {
        override fun areItemsTheSame(oldItem: BmiHistory, newItem: BmiHistory) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: BmiHistory, newItem: BmiHistory) = oldItem == newItem
    }
}