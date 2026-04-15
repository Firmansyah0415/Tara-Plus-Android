package com.tara.tara.ui.bmi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.datepicker.CalendarConstraints
import com.google.android.material.datepicker.DateValidatorPointBackward
import com.google.android.material.datepicker.MaterialDatePicker
import com.tara.tara.R
import com.tara.tara.databinding.ActivityBmiInputBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class BmiInputActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBmiInputBinding
    private var selectedGender: String = "M" // Default Male
    private var birthDateStr: String = ""
    private var calculatedAge: Int = 0
    private var isCalculationDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBmiInputBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGenderSelection()
        setupNumberInputs()
        setupDatePicker()

        setSupportActionBar(binding.toolbar)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        binding.btnCalculate.setOnClickListener { calculateAndNavigate() }
    }

    // MENU OPTION (Opsional, jika pakai toolbar bawaan)
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_bmi, menu)
        return true
    }

    // 3. HANDLE KLIK MENU
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { // ID standar untuk tombol Back/Up
                finish()
                true
            }
            R.id.action_reset -> { // Tombol Reset di Menu
                resetForm()
                Toast.makeText(this, "Data direset", Toast.LENGTH_SHORT).show()
                true
            }
            R.id.action_history -> { // Tombol History di Menu
                startActivity(Intent(this, BmiHistoryActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onResume() {
        super.onResume()
        // Fitur Reset Otomatis saat kembali dari hasil
        if (isCalculationDone) {
            resetForm()
            isCalculationDone = false
        }
    }

    // --- FUNGSI RESET FORM (Hanya Satu Saja) ---
    private fun resetForm() {
        binding.etName.text.clear()
        binding.etAddress.text.clear()

        binding.etBirthDate.text = "Pilih Tanggal"
        binding.etBirthDate.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))

        binding.etHeight.setText("165") // Default value agar user tidak input dari 0
        binding.etWeight.setText("58")  // Default value

        birthDateStr = ""
        calculatedAge = 0
        selectedGender = "M"
        updateGenderUI()

        binding.etName.requestFocus()
    }

    private fun setupGenderSelection() {
        updateGenderUI()
        binding.cardMale.setOnClickListener {
            selectedGender = "M"
            updateGenderUI()
        }
        binding.cardFemale.setOnClickListener {
            selectedGender = "F"
            updateGenderUI()
        }
    }

    private fun updateGenderUI() {
        val colorPrimary = ContextCompat.getColor(this, R.color.bmi_primary)
        val colorTransparent = Color.TRANSPARENT
        val colorBgSelected = ContextCompat.getColor(this, R.color.bmi_primary_variant)
        val colorBgNormal = ContextCompat.getColor(this, R.color.bmi_input_bg)

        if (selectedGender == "M") {
            binding.cardMale.strokeColor = colorPrimary
            binding.cardMale.setCardBackgroundColor(colorBgSelected)
            binding.cardFemale.strokeColor = colorTransparent
            binding.cardFemale.setCardBackgroundColor(colorBgNormal)
        } else {
            binding.cardFemale.strokeColor = colorPrimary
            binding.cardFemale.setCardBackgroundColor(colorBgSelected)
            binding.cardMale.strokeColor = colorTransparent
            binding.cardMale.setCardBackgroundColor(colorBgNormal)
        }
    }

    private fun setupNumberInputs() {
        binding.btnHeightPlus.setOnClickListener {
            val current = binding.etHeight.text.toString().toIntOrNull() ?: 0
            binding.etHeight.setText((current + 1).toString())
        }
        binding.btnHeightMinus.setOnClickListener {
            val current = binding.etHeight.text.toString().toIntOrNull() ?: 0
            if (current > 0) binding.etHeight.setText((current - 1).toString())
        }
        binding.btnWeightPlus.setOnClickListener {
            val current = binding.etWeight.text.toString().toIntOrNull() ?: 0
            binding.etWeight.setText((current + 1).toString())
        }
        binding.btnWeightMinus.setOnClickListener {
            val current = binding.etWeight.text.toString().toIntOrNull() ?: 0
            if (current > 0) binding.etWeight.setText((current - 1).toString())
        }
    }

    private fun setupDatePicker() {
        binding.etBirthDate.setOnClickListener {
            val constraintsBuilder = CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now())

            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Pilih Tanggal Lahir")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .setCalendarConstraints(constraintsBuilder.build())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                calendar.timeInMillis = selection

                val displayFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
                val formattedDate = displayFormat.format(calendar.time)

                binding.etBirthDate.text = formattedDate
                binding.etBirthDate.setTextColor(Color.BLACK)

                val currentCalendar = Calendar.getInstance()
                val birthYear = calendar.get(Calendar.YEAR)
                val currentYear = currentCalendar.get(Calendar.YEAR)
                calculatedAge = currentYear - birthYear

                if (currentCalendar.get(Calendar.DAY_OF_YEAR) < calendar.get(Calendar.DAY_OF_YEAR)) {
                    calculatedAge--
                }
                if (calculatedAge < 0) calculatedAge = 0

                birthDateStr = formattedDate
            }
            datePicker.show(supportFragmentManager, "BMI_DATE_PICKER")
        }
    }

    private fun calculateAndNavigate() {
        val name = binding.etName.text.toString()
        val address = binding.etAddress.text.toString()
        val heightStr = binding.etHeight.text.toString()
        val weightStr = binding.etWeight.text.toString()

        if (name.isEmpty() || heightStr.isEmpty() || weightStr.isEmpty() || birthDateStr.isEmpty()) {
            Toast.makeText(this, "Mohon lengkapi semua data", Toast.LENGTH_SHORT).show()
            return
        }

        val heightCm = heightStr.toFloat()
        val weightKg = weightStr.toFloat()
        val heightM = heightCm / 100
        val bmi = weightKg / (heightM * heightM)

        val autoCategory = if (calculatedAge >= 20) "Adult" else "Child"

        val intent = Intent(this, BmiResultActivity::class.java).apply {
            putExtra("BMI_SCORE", bmi)
            putExtra("NAME", name)
            putExtra("ADDRESS", address)
            putExtra("AGE", calculatedAge)
            putExtra("HEIGHT", heightCm)
            putExtra("WEIGHT", weightKg)
            putExtra("GENDER", selectedGender)
            putExtra("CATEGORY", autoCategory)
        }
        startActivity(intent)
        isCalculationDone = true
    }
}