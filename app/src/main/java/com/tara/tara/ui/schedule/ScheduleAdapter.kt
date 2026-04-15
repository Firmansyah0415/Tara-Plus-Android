package com.tara.tara.ui.schedule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.data.model.Schedule
import com.tara.tara.databinding.ItemScheduleBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ScheduleAdapter(
    private val onItemClick: (Schedule) -> Unit = {}
) : ListAdapter<Schedule, ScheduleAdapter.ScheduleViewHolder>(ScheduleDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScheduleViewHolder {
        val binding = ItemScheduleBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ScheduleViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ScheduleViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ScheduleViewHolder(
        private val binding: ItemScheduleBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(schedule: Schedule) {
            binding.apply {
                tvTitle.text = schedule.title
                tvLocation.text = schedule.location

                // Parse tanggal dan waktu tanpa timezone conversion
                val dateTime = parseDateTime(schedule.scheduleDate)
                tvTime.text = formatTime(schedule.scheduleDate) // Langsung dari string
                tvDate.text = formatDay(schedule.scheduleDate)   // Langsung dari string
                tvMonth.text = formatMonth(schedule.scheduleDate) // Langsung dari string
                tvYear.text = formatYear(schedule.scheduleDate)   // Langsung dari string

                // Set click listeners
                root.setOnClickListener { onItemClick(schedule) }
            }
        }

        private fun parseDateTime(dateTimeString: String): Date {
            return try {
                // Parse tanpa timezone conversion untuk menghindari bug waktu
                val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
                // TIDAK set timezone UTC agar tidak ada konversi
                inputFormat.parse(dateTimeString) ?: Date()
            } catch (e: Exception) {
                try {
                    val inputFormat2 = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                    // TIDAK set timezone UTC agar tidak ada konversi
                    inputFormat2.parse(dateTimeString) ?: Date()
                } catch (e2: Exception) {
                    Date()
                }
            }
        }

        // Parse waktu langsung dari string tanpa Date object
        private fun formatTime(dateTimeString: String): String {
            return try {
                // Extract waktu langsung dari string "2025-08-25T10:00:00.000000Z"
                val timePart = dateTimeString.substringAfter("T").substringBefore(".")
                val timeComponents = timePart.split(":")

                if (timeComponents.size >= 2) {
                    val hour = timeComponents[0]
                    val minute = timeComponents[1]
                    "$hour:$minute WITA"
                } else {
                    "00:00 WITA"
                }
            } catch (e: Exception) {
                "00:00 WITA"
            }
        }

        // Parse tanggal langsung dari string tanpa Date object
        private fun formatDay(dateTimeString: String): String {
            return try {
                // Extract tanggal langsung dari string "2025-08-25T10:00:00.000000Z"
                val datePart = dateTimeString.substringBefore("T")
                val dateComponents = datePart.split("-")

                if (dateComponents.size >= 3) {
                    dateComponents[2] // Ambil hari (25)
                } else {
                    "01"
                }
            } catch (e: Exception) {
                "01"
            }
        }

        private fun formatMonth(dateTimeString: String): String {
            return try {
                // Extract bulan langsung dari string "2025-08-25T10:00:00.000000Z"
                val datePart = dateTimeString.substringBefore("T")
                val dateComponents = datePart.split("-")

                if (dateComponents.size >= 3) {
                    val monthNumber = dateComponents[1].toInt()
                    getMonthName(monthNumber)
                } else {
                    "Jan"
                }
            } catch (e: Exception) {
                "Jan"
            }
        }

        private fun formatYear(dateTimeString: String): String {
            return try {
                // Extract tahun langsung dari string "2025-08-25T10:00:00.000000Z"
                val datePart = dateTimeString.substringBefore("T")
                val dateComponents = datePart.split("-")

                if (dateComponents.size >= 3) {
                    dateComponents[0] // Ambil tahun (2025)
                } else {
                    "2025"
                }
            } catch (e: Exception) {
                "2025"
            }
        }

        private fun getMonthName(monthNumber: Int): String {
            return when (monthNumber) {
                1 -> "Jan"
                2 -> "Feb"
                3 -> "Mar"
                4 -> "Apr"
                5 -> "Mei"
                6 -> "Jun"
                7 -> "Jul"
                8 -> "Agu"
                9 -> "Sep"
                10 -> "Okt"
                11 -> "Nov"
                12 -> "Des"
                else -> "Jan"
            }
        }
    }

    class ScheduleDiffCallback : DiffUtil.ItemCallback<Schedule>() {
        override fun areItemsTheSame(oldItem: Schedule, newItem: Schedule): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Schedule, newItem: Schedule): Boolean {
            return oldItem == newItem
        }
    }
}