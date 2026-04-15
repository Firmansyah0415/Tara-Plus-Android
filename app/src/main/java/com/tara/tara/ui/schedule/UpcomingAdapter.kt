package com.tara.tara.ui.schedule

import android.text.Html
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.R
import com.tara.tara.data.model.Schedule
// PERUBAHAN 1: Import Binding yang baru (sesuai nama file XML item_schedule_list.xml)
import com.tara.tara.databinding.ItemScheduleListBinding
import com.tara.tara.util.DateUtils

class UpcomingAdapter(
    private val onItemClick: (Schedule) -> Unit
) : ListAdapter<Schedule, UpcomingAdapter.ScheduleViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        // PERUBAHAN 2: Inflate binding yang baru
        val binding = ItemScheduleListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ScheduleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // PERUBAHAN 3: Ubah tipe binding di constructor ViewHolder
    inner class ScheduleViewHolder(private val binding: ItemScheduleListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(schedule: Schedule) {
            binding.apply {
                tvScheduleTitle.text = schedule.title
                val descriptionText = schedule.description ?: ""
                val targetSchedule = schedule.targetAudience ?: ""

                if (descriptionText.isNotEmpty()) {
                    // Hanya parse HTML jika teks tidak kosong
                    tvScheduleDescription.text = Html.fromHtml(descriptionText, Html.FROM_HTML_MODE_COMPACT)
                    tvScheduleDescription.visibility = View.VISIBLE
                } else {
                    // Jika kosong/null, sembunyikan atau kosongkan teksnya
                    tvScheduleDescription.text = "Jangan lewatkan jadwal pemeriksaan kesehatan ini"
                    // Opsional: Hilangkan view agar rapi
                    // tvScheduleDescription.visibility = View.GONE
                }

                // Logic Target Audiens
                if (targetSchedule.isNotEmpty()) {
                    tvScheduleTarget.visibility = View.VISIBLE
                    // Tambahkan label "Target:" agar lebih jelas
                    tvScheduleTarget.text = "Target: ${schedule.targetAudience}"
                } else {
                    tvScheduleTarget.text = "Target: Semua Kalangan"
                    // Jika GONE, ConstraintLayout otomatis menaikkan layout di bawahnya
                    // tvScheduleTarget.visibility = View.GONE
                }

                tvScheduleDate.text = DateUtils.formatDateFromString(schedule.scheduleDate)
                val formattedTime = DateUtils.formatTimeFromString(schedule.scheduleDate)
                tvScheduleTime.text = "$formattedTime WITA - Selesai"
                tvScheduleLocation.text = schedule.location

                ivDoctorProfile.setImageResource(R.drawable.doctor_profile)

                root.setOnClickListener {
                    onItemClick(schedule)
                }
            }
        }
    }

    private class DiffCallback : DiffUtil.ItemCallback<Schedule>() {
        override fun areItemsTheSame(oldItem: Schedule, newItem: Schedule): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Schedule, newItem: Schedule): Boolean {
            return oldItem == newItem
        }
    }
}