package com.tara.tara.ui.bmi

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.tara.tara.R
import com.tara.tara.data.local.BmiHistory
import com.tara.tara.databinding.ActivityBmiResultBinding
import com.tara.tara.viewmodel.bmi.BmiViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class BmiResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBmiResultBinding
    private val viewModel: BmiViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBmiResultBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. SETUP TOOLBAR (Material 3)
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        val bmi = intent.getFloatExtra("BMI_SCORE", 0f)
        val name = intent.getStringExtra("NAME") ?: "-"
        val address = intent.getStringExtra("ADDRESS") ?: "-"
        val age = intent.getIntExtra("AGE", 0)
        val height = intent.getFloatExtra("HEIGHT", 0f)
        val weight = intent.getFloatExtra("WEIGHT", 0f)
        val gender = intent.getStringExtra("GENDER") ?: "M"
        val category = intent.getStringExtra("CATEGORY") ?: "Adult"

        // Set Data Basic
        binding.tvResultName.text = name
        binding.tvResultAddress.text = address
        binding.tvBmiScore.text = String.format("%.1f", bmi)
        binding.tvResultAge.text = "$age Tahun"
        binding.tvResultHeight.text = "${height.toInt()} cm"
        binding.tvResultWeight.text = "${weight.toInt()} kg"

        binding.ivResultGender.setImageResource(
            if (gender == "M") R.drawable.ic_male_avatar else R.drawable.ic_female_avatar
        )

        // Tentukan Status & Saran
        val (statusTitle, adviceText) = determineStatusAndAdvice(bmi, category, age, gender)

        binding.tvBmiCategoryTitle.text = statusTitle
        binding.tvBmiAdvice.text = adviceText

        // Tampilkan Rekomendasi Berat Ideal
        showIdealWeightRecommendation(height, category)

        // Simpan Riwayat
        saveToHistory(bmi, weight, height, category, statusTitle, gender, age, name)
    }

    // Handle Tombol Back di Toolbar
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun determineStatusAndAdvice(
        bmi: Float,
        category: String,
        age: Int,
        gender: String
    ): Pair<String, String> {
        return if (category == "Adult") {
            when {
                bmi < 18.5 -> "Berat Badan Kurang" to "Risiko kesehatan meningkat. Perbanyak asupan bergizi."
                bmi < 23.0 -> "Berat Badan Normal" to "Risiko kesehatan minimal. Pertahankan pola hidup sehat!"
                bmi < 25.0 -> "Kelebihan Berat Badan" to "Risiko meningkat. Mulai kurangi gula/lemak dan olahraga."
                bmi < 30.0 -> "Obesitas Tingkat I" to "Risiko tinggi. Perlu program diet."
                else -> "Obesitas Tingkat II" to "Risiko SANGAT tinggi. Segera konsultasi medis."
            }
        } else {
            val percentile = calculateSimulatedPercentile(bmi, age, gender)
            when {
                percentile < 5 -> "Kurus" to "Berat badan di bawah standar. Perlu evaluasi nutrisi."
                percentile < 85 -> "Berat Badan Sehat" to "Tumbuh kembang sehat sesuai usia."
                percentile < 95 -> "Gemuk" to "Risiko obesitas. Perhatikan diet dan aktivitas."
                else -> "Obesitas" to "Risiko kesehatan jangka panjang tinggi. Konsultasi dokter anak."
            }
        }
    }

    private fun calculateSimulatedPercentile(bmi: Float, age: Int, gender: String): Int {
        return when {
            bmi < 14 -> 3
            bmi < 18 -> 50
            bmi < 22 -> 90
            else -> 98
        }
    }

    // Fitur: Berat Ideal
    private fun showIdealWeightRecommendation(heightCm: Float, category: String) {
        val heightM = heightCm / 100
        val heightSquared = heightM * heightM

        val idealText = if (category == "Adult") {
            // Rumus: (18.5 s/d 22.9) x Tinggi^2
            val minIdealWeight = 18.5f * heightSquared
            val maxIdealWeight = 22.9f * heightSquared

            "Berat Badan Ideal Anda:\n${String.format("%.1f", minIdealWeight)} kg - ${String.format("%.1f", maxIdealWeight)} kg"
        } else {
            "Target Sehat:\nPersentil ke-5 hingga ke-85"
        }

        binding.tvIdealWeight.text = idealText
        // binding.tvIdealWeight.visibility = View.VISIBLE (Default visible di XML)
    }

    private fun saveToHistory(
        bmi: Float, weight: Float, height: Float, category: String,
        status: String, gender: String, age: Int, name: String
    ) {
        val currentDate = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date())

        val history = BmiHistory(
            name = name,
            date = currentDate,
            bmi = bmi,
            weight = weight,
            height = height,
            category = category,
            status = status,
            gender = gender,
            age = age
        )
        viewModel.saveHistory(history)
    }
}