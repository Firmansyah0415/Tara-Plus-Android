package com.tara.tara.ui.balita

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Measurement
import com.tara.tara.databinding.ItemMeasurementHistoryBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MeasurementHistoryAdapter : ListAdapter<Measurement, MeasurementHistoryAdapter.MeasurementViewHolder>(MeasurementDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeasurementViewHolder {
        val binding = ItemMeasurementHistoryBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MeasurementViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MeasurementViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MeasurementViewHolder(
        private val binding: ItemMeasurementHistoryBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(measurement: Measurement) {
            binding.apply {
                tvTanggal.text = formatDate(measurement.measurementDate)
                tvTinggi.text = measurement.height
                tvBerat.text = measurement.weight
                tvLengan.text = measurement.armCircumference
                tvKepala.text = measurement.headCircumference
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }
    }
}

class MeasurementDiffCallback : DiffUtil.ItemCallback<Measurement>() {
    override fun areItemsTheSame(oldItem: Measurement, newItem: Measurement): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Measurement, newItem: Measurement): Boolean {
        return oldItem == newItem
    }
}