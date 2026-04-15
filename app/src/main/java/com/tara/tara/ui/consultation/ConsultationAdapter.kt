package com.tara.tara.ui.consultation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Consultation
import com.tara.tara.databinding.ItemConsultationBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ConsultationAdapter(
    private val onItemClick: (Consultation) -> Unit
) : ListAdapter<Consultation, ConsultationAdapter.ConsultationViewHolder>(ConsultationDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsultationViewHolder {
        val binding = ItemConsultationBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ConsultationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ConsultationViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ConsultationViewHolder(
        private val binding: ItemConsultationBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(consultation: Consultation) {
            binding.apply {
                textViewSubject.text = consultation.subject
                textViewStatus.text = consultation.status.uppercase()
                textViewDate.text = formatDate(consultation.createdAt)

                // Set status color
                when (consultation.status.lowercase()) {
                    "open" -> {
                        textViewStatus.setTextColor(
                            itemView.context.getColor(android.R.color.holo_green_dark)
                        )
                    }
                    "closed" -> {
                        textViewStatus.setTextColor(
                            itemView.context.getColor(android.R.color.holo_red_dark)
                        )
                    }
                    else -> {
                        textViewStatus.setTextColor(
                            itemView.context.getColor(android.R.color.holo_orange_dark)
                        )
                    }
                }

                // Show message count if available
                consultation.messages?.let { messages ->
                    if (messages.isNotEmpty()) {
                        textViewMessageCount.text = "${messages.size} pesan"
                        textViewMessageCount.visibility = android.view.View.VISIBLE
                    } else {
                        textViewMessageCount.visibility = android.view.View.GONE
                    }
                } ?: run {
                    textViewMessageCount.visibility = android.view.View.GONE
                }

                root.setOnClickListener {
                    onItemClick(consultation)
                }
            }
        }

        private fun formatDate(dateString: String): String {
            return try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
                inputFormat.timeZone = TimeZone.getTimeZone("UTC")
                val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                // Keep output format in local timezone for user display
                val date = inputFormat.parse(dateString)
                outputFormat.format(date ?: Date())
            } catch (e: Exception) {
                dateString
            }
        }
    }

    private class ConsultationDiffCallback : DiffUtil.ItemCallback<Consultation>() {
        override fun areItemsTheSame(oldItem: Consultation, newItem: Consultation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Consultation, newItem: Consultation): Boolean {
            return oldItem == newItem
        }
    }
}