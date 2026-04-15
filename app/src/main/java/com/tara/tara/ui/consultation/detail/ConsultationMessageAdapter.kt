package com.tara.tara.ui.consultation.detail

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Message
import com.tara.tara.databinding.ItemMessageAdminBinding
import com.tara.tara.databinding.ItemMessageUserBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class ConsultationMessageAdapter : ListAdapter<Message, RecyclerView.ViewHolder>(MessageDiffCallback()) {

    companion object {
        private const val VIEW_TYPE_USER = 1
        private const val VIEW_TYPE_ADMIN = 2
    }

    override fun getItemViewType(position: Int): Int {
        val message = getItem(position)
        val bodyTrimmed = message.body?.trim() ?: ""
        // Jika body mengandung <p>, berarti balasan admin
        return if (bodyTrimmed.contains("<p>", ignoreCase = true)) {
            VIEW_TYPE_ADMIN
        } else {
            VIEW_TYPE_USER
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            VIEW_TYPE_USER -> {
                val binding = ItemMessageUserBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                UserMessageViewHolder(binding)
            }
            VIEW_TYPE_ADMIN -> {
                val binding = ItemMessageAdminBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                AdminMessageViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val message = getItem(position)
        when (holder) {
            is UserMessageViewHolder -> holder.bind(message)
            is AdminMessageViewHolder -> holder.bind(message)
        }
    }

    inner class UserMessageViewHolder(
        private val binding: ItemMessageUserBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            binding.apply {
                textViewMessage.text = message.body ?: ""
                textViewTime.text = formatTime(message.createdAt)
            }
        }
    }

    inner class AdminMessageViewHolder(
        private val binding: ItemMessageAdminBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(message: Message) {
            // Hapus tag <p>, newline, spasi ekstra agar balon sesuai teks
            val bodyText = message.body?.trim()
                ?.replace("<p>", "")
                ?.replace("</p>", "")
                ?.replace("\n", "")
                ?: ""

            binding.apply {
                textViewMessage.apply {
                    text = HtmlCompat.fromHtml(bodyText, HtmlCompat.FROM_HTML_MODE_COMPACT)
                    movementMethod = android.text.method.LinkMovementMethod.getInstance()
                }
                textViewTime.text = formatTime(message.createdAt)
            }
        }
    }

    private fun formatTime(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }

    private class MessageDiffCallback : DiffUtil.ItemCallback<Message>() {
        override fun areItemsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Message, newItem: Message): Boolean {
            return oldItem == newItem
        }
    }
}