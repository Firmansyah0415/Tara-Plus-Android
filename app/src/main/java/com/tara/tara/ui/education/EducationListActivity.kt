package com.tara.tara.ui.education

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.tara.tara.R
import com.tara.tara.databinding.ActivityEducationListBinding
import com.tara.tara.ui.education.adapter.EducationListAdapter
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.education.EducationListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class EducationListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEducationListBinding
    private val viewModel: EducationListViewModel by viewModels()
    private lateinit var educationAdapter: EducationListAdapter

    private var categorySlug: String? = null
    private var categoryName: String? = null

    companion object {
        const val EXTRA_CATEGORY_SLUG = "EXTRA_CATEGORY_SLUG"
        const val EXTRA_CATEGORY_NAME = "EXTRA_CATEGORY_NAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEducationListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Kode untuk status bar biarkan seperti ini, sudah benar
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = getColor(R.color.primary)
        WindowInsetsControllerCompat(window, window.decorView)
            .isAppearanceLightStatusBars = true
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

        categorySlug = intent.getStringExtra(EXTRA_CATEGORY_SLUG)
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME) ?: "Edukasi"

        setupUI()
        setupRecyclerView()
        observeViewModel()

        categorySlug?.let { slug ->
            viewModel.getEducationsByCategory(slug) // Panggilan awal diubah ke versi sederhana
        } ?: run {
            Toast.makeText(this, "Kategori tidak valid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupUI() {
        binding.toolbar.apply {
            title = categoryName
            setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            categorySlug?.let { slug ->
                // Panggil ViewModel untuk refresh
                viewModel.getEducationsByCategory(slug)
            }
        }
    }

    private fun setupRecyclerView() {
        educationAdapter = EducationListAdapter { education ->
            val intent = Intent(this, EducationDetailActivity::class.java)
            intent.putExtra(EducationDetailActivity.EXTRA_EDUCATION_SLUG, education.slug)
            startActivity(intent)
        }

        binding.rvEducations.apply {
            layoutManager = GridLayoutManager(this@EducationListActivity, 2)
            adapter = educationAdapter
            setHasFixedSize(true)

            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as GridLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                        viewModel.loadMoreEducations()
                    }
                }
            })
        }
    }

    // --- PERUBAHAN UTAMA ADA DI FUNGSI INI ---
    private fun observeViewModel() {
        viewModel.educations.observe(this) { result ->
            binding.swipeRefresh.isRefreshing = false

            when (result) {
                is Resource.Loading -> {
                    // Hanya tampilkan progress bar utama jika daftar masih kosong (saat load pertama)
                    if (educationAdapter.currentList.isEmpty()) {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.rvEducations.visibility = View.GONE
                        binding.tvEmpty.visibility = View.GONE
                    }
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE

                    val educations = result.data
                    if (!educations.isNullOrEmpty()) {
                        binding.rvEducations.visibility = View.VISIBLE
                        binding.tvEmpty.visibility = View.GONE
                        educationAdapter.submitList(educations)
                    } else {
                        // Tampilkan empty state hanya jika adapter benar-benar kosong
                        if (educationAdapter.currentList.isEmpty()) {
                            binding.rvEducations.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                        }
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    // Tampilkan pesan error, tapi jangan sembunyikan data yang sudah ada
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    // Tampilkan empty state hanya jika adapter kosong
                    if (educationAdapter.currentList.isEmpty()) {
                        binding.rvEducations.visibility = View.GONE
                        binding.tvEmpty.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
}