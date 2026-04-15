package com.tara.tara.ui.consultation.create

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import com.tara.tara.R
import com.tara.tara.databinding.ActivityConsultationCreateBinding
import com.tara.tara.viewmodel.consultation.ConsultationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class ConsultationCreateActivity : AppCompatActivity() {

    private lateinit var binding: ActivityConsultationCreateBinding
    private val viewModel: ConsultationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityConsultationCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // bikin status bar transparan sekali untuk semua activity
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // atur warna status bar
        window.statusBarColor = getColor(R.color.primary)

        // atur warna teks/icon status bar → true = icon gelap (hitam), false = icon terang (putih)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = true

        // otomatis kasih padding top di root view sesuai status bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content)) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(
                view.paddingLeft,
                statusBarInsets.top,
                view.paddingRight,
                view.paddingBottom
            )
            insets
        }

        setupToolbar()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Konsultasi Baru"
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressed()
        }
    }

    private fun setupClickListeners() {
        binding.buttonSubmit.setOnClickListener {
            submitConsultation()
        }
    }

    private fun submitConsultation() {
        val subject = binding.editTextSubject.text.toString().trim()
        val body = binding.editTextBody.text.toString().trim()

        // Validation
        if (subject.isEmpty()) {
            binding.editTextSubject.error = "Subjek tidak boleh kosong"
            binding.editTextSubject.requestFocus()
            return
        }

        if (body.isEmpty()) {
            binding.editTextBody.error = "Pesan tidak boleh kosong"
            binding.editTextBody.requestFocus()
            return
        }

        // Clear errors
        binding.editTextSubject.error = null
        binding.editTextBody.error = null

        // Submit consultation
        viewModel.createConsultation(subject, body)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.isLoading.collect { isLoading ->
                binding.buttonSubmit.isEnabled = !isLoading
                binding.progressBar.visibility = if (isLoading) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                if (isLoading) {
                    binding.buttonSubmit.text = "Mengirim..."
                } else {
                    binding.buttonSubmit.text = "Kirim Konsultasi"
                }
            }
        }

        lifecycleScope.launch {
            viewModel.error.collect { error ->
                error?.let {
                    Toast.makeText(this@ConsultationCreateActivity, it, Toast.LENGTH_LONG).show()
                }
            }
        }

        lifecycleScope.launch {
            viewModel.consultationCreated.collect { created ->
                if (created) {
                    Toast.makeText(
                        this@ConsultationCreateActivity,
                        "Konsultasi berhasil dibuat",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }
    }
}
