package com.tara.tara.ui.bmi

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.data.local.BmiHistory
import com.tara.tara.databinding.ActivityBmiHistoryBinding
import com.tara.tara.viewmodel.bmi.BmiViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class BmiHistoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBmiHistoryBinding
    private val viewModel: BmiViewModel by viewModels()

    private val historyAdapter = BmiHistoryAdapter { history ->
        showDeleteConfirmationDialog(history)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBmiHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. SETUP TOOLBAR MATERIAL 3
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true) // Munculkan tombol back
        supportActionBar?.setDisplayShowHomeEnabled(true)

        setupRecyclerView()

        // Hapus listener manual binding.btnBack karena sudah pakai toolbar bawaan

        // Observasi Data
        viewModel.allHistory.observe(this) { historyList ->
            historyAdapter.submitList(historyList)
        }
    }

    // 2. HANDLE KLIK TOMBOL BACK DI TOOLBAR
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> { // ID standar tombol back di Android
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showDeleteConfirmationDialog(history: BmiHistory) {
        // Warnai Icon
        val icon = androidx.core.content.ContextCompat.getDrawable(this, R.drawable.ic_delete)
        icon?.setTint(androidx.core.content.ContextCompat.getColor(this, R.color.bmi_primary))

        val dialog = com.google.android.material.dialog.MaterialAlertDialogBuilder(this, R.style.Theme_App_Dialog_Logout)
            .setIcon(icon)
            .setTitle("Hapus Riwayat")
            .setMessage("Hapus data BMI milik ${history.name} tanggal ${history.date}?")
            .setPositiveButton("Hapus") { _, _ ->
                viewModel.deleteHistory(history)
                Toast.makeText(this, "Data dihapus", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Batal", null)
            .show()

        // Ubah tombol hapus jadi merah
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE)
            .setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.holo_red_dark))
    }

    private fun setupRecyclerView() {
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(this@BmiHistoryActivity)
            adapter = historyAdapter
        }
    }
}