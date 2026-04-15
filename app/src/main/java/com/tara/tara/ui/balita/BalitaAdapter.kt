package com.tara.tara.ui.balita

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Balita
import com.tara.tara.databinding.ItemBalitaBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BalitaAdapter(
    private val onItemClick: (Balita) -> Unit
) : ListAdapter<Balita, BalitaAdapter.BalitaViewHolder>(BalitaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BalitaViewHolder {
        val binding = ItemBalitaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return BalitaViewHolder(binding) // Hapus onItemClick dari sini
    }

    override fun onBindViewHolder(holder: BalitaViewHolder, position: Int) {
        val balita = getItem(position)
        holder.bind(balita)
        // Pindahkan listener ke sini agar lebih efisien
        holder.itemView.setOnClickListener {
            onItemClick(balita)
        }
    }

    class BalitaViewHolder(
        private val binding: ItemBalitaBinding
    ) : RecyclerView.ViewHolder(binding.root) { // Hapus onItemClick dari konstruktor

        fun bind(balita: Balita) {
            binding.apply {
                tvNamaBalita.text = balita.name
                tvNamaOrangtua.text = balita.parent.name

                val displayDate = balita.lastMeasurement?.measurementDate ?: balita.firstMeasurement?.measurementDate

                if (displayDate != null) {
                    tvPengukuranTerakhir.text = formatDate(displayDate)
                } else {
                    tvPengukuranTerakhir.text = "Belum ada pengukuran"
                }
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }
    }
}

class BalitaDiffCallback : DiffUtil.ItemCallback<Balita>() {
    override fun areItemsTheSame(oldItem: Balita, newItem: Balita): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Balita, newItem: Balita): Boolean {
        return oldItem == newItem
    }
}