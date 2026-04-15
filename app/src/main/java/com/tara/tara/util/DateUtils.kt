package com.tara.tara.util

import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateUtils {

    private const val DATE_FORMAT = "yyyy-MM-dd HH:mm:ss"
    private const val DISPLAY_DATE_FORMAT = "dd MMM yyyy"
    private const val DISPLAY_TIME_FORMAT = "HH:mm"

    fun getTimeAgo(dateString: String): String {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = sdf.parse(dateString) ?: return dateString
            val now = Date()

            val diffInMillis = now.time - date.time
            val diffInMinutes = TimeUnit.MILLISECONDS.toMinutes(diffInMillis)
            val diffInHours = TimeUnit.MILLISECONDS.toHours(diffInMillis)
            val diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis)

            when {
                diffInMinutes < 1 -> "Baru saja"
                diffInMinutes < 60 -> "${diffInMinutes} menit lalu"
                diffInHours < 24 -> "${diffInHours} jam lalu"
                diffInDays < 7 -> "${diffInDays} hari lalu"
                else -> formatDate(dateString)
            }
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatDate(dateString: String): String {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = sdf.parse(dateString) ?: return dateString
            val displaySdf = SimpleDateFormat(DISPLAY_DATE_FORMAT, Locale.getDefault())
            displaySdf.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTime(dateString: String): String {
        return try {
            val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val date = sdf.parse(dateString) ?: return dateString
            val displaySdf = SimpleDateFormat(DISPLAY_TIME_FORMAT, Locale.getDefault())
            displaySdf.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatToMakassarTime(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
            inputFormat.timeZone = TimeZone.getTimeZone("UTC")

            val outputFormat = SimpleDateFormat("EEEE, dd MMMM yyyy, HH:mm", Locale("id", "ID"))
            outputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar")

            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatTimeOnlyToMakassar(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())

            // --- UBAH BARIS INI ---
            // Sebelumnya: inputFormat.timeZone = TimeZone.getTimeZone("UTC")
            // Diubah menjadi:
            inputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar") // Anggap input sudah dalam WITA

            // Kode di bawah ini tidak perlu diubah
            val outputFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
            outputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar")

            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    // Lakukan perubahan yang sama untuk fungsi formatDateOnlyToMakassar jika diperlukan
    fun formatDateOnlyToMakassar(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())

            // --- UBAH BARIS INI JUGA ---
            inputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar") // Anggap input sudah dalam WITA

            val outputFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
            outputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar")

            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }

//    fun formatDateOnlyToMakassar(dateString: String): String {
//        return try {
//            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
//            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
//
//            // Format output hanya untuk tanggal
//            val outputFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
//            outputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar")
//
//            val date = inputFormat.parse(dateString)
//            date?.let { outputFormat.format(it) } ?: dateString
//        } catch (e: Exception) {
//            dateString
//        }
//    }
//
//    // BARU: Fungsi untuk memformat WAKTU saja
//    fun formatTimeOnlyToMakassar(dateString: String): String {
//        return try {
//            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS'Z'", Locale.getDefault())
//            inputFormat.timeZone = TimeZone.getTimeZone("UTC")
//
//            // Format output hanya untuk waktu
//            val outputFormat = SimpleDateFormat("HH:mm", Locale("id", "ID"))
//            outputFormat.timeZone = TimeZone.getTimeZone("Asia/Makassar")
//
//            val date = inputFormat.parse(dateString)
//            date?.let { outputFormat.format(it) } ?: ""
//        } catch (e: Exception) {
//            ""
//        }
//    }

    // ... (import dan fungsi lain yang sudah ada)

    // BARU: Fungsi untuk mengambil TANGGAL saja dari string
    fun formatDateFromString(dateTimeString: String): String {
        return try {
            val datePart = dateTimeString.substringBefore("T")
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(datePart)
            date?.let { outputFormat.format(it) } ?: datePart
        } catch (e: Exception) {
            dateTimeString.substringBefore("T") // Fallback
        }
    }

    // BARU: Fungsi untuk mengambil WAKTU saja dari string (sesuai contoh Anda)
    fun formatTimeFromString(dateTimeString: String): String {
        return try {
            val timePart = dateTimeString.substringAfter("T").substringBefore(".")
            val timeComponents = timePart.split(":")
            if (timeComponents.size >= 2) {
                "${timeComponents[0]}:${timeComponents[1]}" // Menghasilkan "07:30"
            } else {
                "N/A"
            }
        } catch (e: Exception) {
            "N/A"
        }
    }

    fun removeHtmlTags(html: String): String {
        return html.replace(Regex("<[^>]*>"), "")
            .replace("&nbsp;", " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .trim()
    }
}