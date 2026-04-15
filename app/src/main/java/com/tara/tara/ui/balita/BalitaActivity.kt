package com.tara.tara.ui.balita

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.R
import com.tara.tara.databinding.ActivityBalitaBinding
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.balita.BalitaViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class BalitaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBalitaBinding
    private val viewModel: BalitaViewModel by viewModels()
    private lateinit var balitaAdapter: BalitaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBalitaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Pengaturan status bar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = false // false untuk icon terang (putih)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val statusBarInsets = insets.getInsets(WindowInsetsCompat.Type.statusBars())
            view.setPadding(0, statusBarInsets.top, 0, 0)
            insets
        }


        setupToolbar()
        setupRecyclerView()
        setupSearchView()
        setupSwipeRefresh()
        observeViewModel()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            title = "Bank Data Balita"
        }
    }

    private fun setupRecyclerView() {
        // --- PERBAIKAN DILAKUKAN DI BLOK INI ---
        balitaAdapter = BalitaAdapter { balita ->
            val intent = Intent(this, BalitaDetailActivity::class.java).apply {
                putExtra("BALITA_ID", balita.id)
                putExtra("BALITA_NAME", balita.name)

                // Kirim data pengukuran pertama dari objek 'firstMeasurement'
                // Dibuat aman dengan null-check (?) dan elvis operator (?:)
                putExtra("FIRST_MEASUREMENT_DATE", balita.firstMeasurement?.measurementDate ?: "")
                putExtra("FIRST_HEIGHT", balita.firstMeasurement?.height ?: "")
                putExtra("FIRST_WEIGHT", balita.firstMeasurement?.weight ?: "")
                putExtra("FIRST_ARM_CIRCUMFERENCE", balita.firstMeasurement?.armCircumference ?: "")
                putExtra("FIRST_HEAD_CIRCUMFERENCE", balita.firstMeasurement?.headCircumference ?: "")
            }
            // KEMBALI MENGGUNAKAN startActivity
            startActivity(intent)
        }
        // --- AKHIR DARI BLOK PERBAIKAN ---

        binding.rvBalita.apply {
            layoutManager = LinearLayoutManager(this@BalitaActivity)
            adapter = balitaAdapter

            // Add scroll listener for pagination
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount
                        && firstVisibleItemPosition >= 0) {
                        viewModel.loadMoreBalitas()
                    }
                }
            })
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let { viewModel.searchBalitas(it) }
                binding.searchView.clearFocus() // Sembunyikan keyboard
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    viewModel.searchBalitas("")
                }
                return true
            }
        })
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadBalitas(refresh = true)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.balitas.collect { resource ->
                binding.swipeRefresh.isRefreshing = false // Selalu matikan refresh indicator

                when (resource) {
                    is Resource.Loading -> {
                        // Hanya tampilkan progress bar utama jika daftar masih kosong (saat load pertama)
                        if (balitaAdapter.currentList.isEmpty()) {
                            binding.progressBar.visibility = View.VISIBLE
                            binding.rvBalita.visibility = View.GONE
                            binding.layoutEmpty.root.visibility = View.GONE
                        }
                    }

                    is Resource.Success -> {
                        binding.progressBar.visibility = View.GONE
                        val balitas = resource.data ?: emptyList()

                        if (balitas.isEmpty()) {
                            binding.rvBalita.visibility = View.GONE
                            binding.layoutEmpty.root.visibility = View.VISIBLE
                        } else {
                            binding.rvBalita.visibility = View.VISIBLE
                            binding.layoutEmpty.root.visibility = View.GONE
                            balitaAdapter.submitList(balitas)
                        }
                    }

                    is Resource.Error -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@BalitaActivity, resource.message, Toast.LENGTH_LONG)
                            .show()
                        // Tampilkan empty state hanya jika daftar masih kosong
                        if (balitaAdapter.currentList.isEmpty()) {
                            binding.rvBalita.visibility = View.GONE
                            binding.layoutEmpty.root.visibility = View.VISIBLE
                            binding.layoutEmpty.tvEmptyMessage.text =
                                resource.message ?: "Terjadi kesalahan"
                        }
                    }
                }
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}