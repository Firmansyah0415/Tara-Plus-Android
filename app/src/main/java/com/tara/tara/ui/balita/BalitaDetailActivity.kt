package com.tara.tara.ui.balita

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.data.model.BalitaDetail
import com.tara.tara.data.model.Measurement
import com.tara.tara.databinding.ActivityBalitaDetailBinding
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.balita.BalitaDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.getValue

private fun View.show(show: Boolean) {
    visibility = if (show) View.VISIBLE else View.GONE
}

@AndroidEntryPoint
class BalitaDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBalitaDetailBinding
    private val viewModel: BalitaDetailViewModel by viewModels()
    private lateinit var measurementAdapter: MeasurementHistoryAdapter

    private var firstMeasurementFromIntent: Measurement? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBalitaDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupStatusBar()

        val balitaId = intent.getIntExtra("BALITA_ID", -1)
        val balitaName = intent.getStringExtra("BALITA_NAME") ?: "Detail Balita"

        firstMeasurementFromIntent = createFirstMeasurementFromIntent()

        setupToolbar(balitaName)
        setupRecyclerView()

        populateFirstMeasurementCard()

        observeViewModel()

        if (balitaId != -1) {
            viewModel.loadBalitaDetail(balitaId)
        }
    }

    // Fungsi ini tidak berubah
    private fun createFirstMeasurementFromIntent(): Measurement? {
        // Ambil tanggal, jika tidak ada, hentikan fungsi
        val date = intent.getStringExtra("FIRST_MEASUREMENT_DATE")
        if (date.isNullOrEmpty()) return null

        return Measurement(
            id = 0, // ID bisa 0 atau nilai default lainnya
            balitaId = intent.getIntExtra("BALITA_ID", -1),
            measurementDate = date,
            height = intent.getStringExtra("FIRST_HEIGHT") ?: "0",
            weight = intent.getStringExtra("FIRST_WEIGHT") ?: "0",
            armCircumference = intent.getStringExtra("FIRST_ARM_CIRCUMFERENCE") ?: "0",
            headCircumference = intent.getStringExtra("FIRST_HEAD_CIRCUMFERENCE") ?: "0",
            createdAt = null, // Nilai null karena data ini tidak ada dari Intent
            updatedAt = null  // Nilai null karena data ini tidak ada dari Intent
        )
    }

    // Fungsi ini tidak berubah
    private fun populateFirstMeasurementCard() {
        firstMeasurementFromIntent?.let { measurement ->
            binding.layoutFirstMeasurement.root.show(true)
            binding.layoutFirstMeasurement.apply {
                tvTanggalPengukuranPertama.text = formatDate(measurement.measurementDate)
                tvTinggiBadanPertama.text = "${measurement.height} cm"
                tvBeratBadanPertama.text = "${measurement.weight} kg"
                tvLingkarLenganPertama.text = "${measurement.armCircumference} cm"
                tvLingkarKepalaPertama.text = "${measurement.headCircumference} cm"
            }
        }
    }

    // Fungsi ini tidak berubah
    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.balitaDetail.collect { resource ->
                binding.progressBar.show(resource is Resource.Loading)

                if (resource is Resource.Success) {
                    resource.data?.let { response -> populateDataFromApi(response.data) }
                } else if (resource is Resource.Error) {
                    binding.progressBar.show(false)
                    firstMeasurementFromIntent?.let {
                        // **PERBAIKAN**: Balik urutan agar data pertama di bawah
                        measurementAdapter.submitList(listOf(it).asReversed())
                        binding.layoutMeasurementHistory.root.show(true)
                    }
                }
            }
        }
    }

    // --- PERUBAHAN UTAMA ADA DI FUNGSI INI ---
    private fun populateDataFromApi(balita: BalitaDetail) {
        binding.nestedScrollView.show(true)

        binding.layoutBalitaGeneralData.apply {
            tvNama.text = balita.name
            tvJenisKelamin.text = balita.gender
            tvTanggalLahir.text = formatDate(balita.dateOfBirth)
            tvNamaOrangtua.text = balita.parent?.name ?: "Tidak ada data"
            tvAlamat.text = balita.address
        }

        val apiMeasurements = balita.measurements
        val combinedMeasurements = mutableListOf<Measurement>()

        firstMeasurementFromIntent?.let {
            combinedMeasurements.add(it)
        }
        combinedMeasurements.addAll(apiMeasurements)

        // **PERBAIKAN BUG #2**: Urutkan seluruh riwayat dari tanggal terbaru ke terlama
        val sortedHistory = combinedMeasurements.sortedByDescending { parseDate(it.measurementDate) }

        // Tampilkan riwayat yang sudah diurutkan dengan benar
        measurementAdapter.submitList(sortedHistory)

        val totalMeasurementCount = sortedHistory.size

        // Atur visibilitas berdasarkan jumlah total pengukuran
        binding.layoutLastMeasurement.root.show(totalMeasurementCount > 1)
        binding.layoutMeasurementHistory.root.show(totalMeasurementCount > 0)
        binding.layoutEmptyState.root.show(totalMeasurementCount == 0 && firstMeasurementFromIntent == null)

        // **PERBAIKAN BUG #1**: Jika ada lebih dari 1 pengukuran,
        // ambil data paling atas (terbaru) dari riwayat yang sudah diurutkan
        if (totalMeasurementCount > 1) {
            sortedHistory.firstOrNull()?.let { lastMeasurement ->
                binding.layoutLastMeasurement.apply {
                    tvTanggalPengukuranTerakhir.text = formatDate(lastMeasurement.measurementDate)
                    tvTinggiBadanTerakhir.text = "${lastMeasurement.height} cm"
                    tvBeratBadanTerakhir.text = "${lastMeasurement.weight} kg"
                    tvLingkarLenganTerakhir.text = "${lastMeasurement.armCircumference} cm"
                    tvLingkarKepalaTerakhir.text = "${lastMeasurement.headCircumference} cm"
                }
            }
        }
    }

    // **BARU**: Helper function untuk mengubah String tanggal menjadi objek Date untuk sorting
    private fun parseDate(dateString: String): Date {
        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString) ?: Date(0)
        } catch (e: Exception) {
            Date(0) // Return tanggal paling awal jika format salah
        }
    }

    // Fungsi-fungsi di bawah ini tidak ada perubahan
    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString
        }
    }

    private fun setupStatusBar() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView).isAppearanceLightStatusBars = false
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(0, statusBarInsets.top, 0, 0)
            insets
        }
    }

    private fun setupToolbar(title: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            this.title = title
        }
    }

    private fun setupRecyclerView() {
        measurementAdapter = MeasurementHistoryAdapter()
        binding.layoutMeasurementHistory.rvMeasurementHistory.apply {
            layoutManager = LinearLayoutManager(this@BalitaDetailActivity)
            adapter = measurementAdapter
            isNestedScrollingEnabled = false
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
