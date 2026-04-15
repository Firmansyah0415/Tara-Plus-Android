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
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.databinding.ActivityEducationBinding
import com.tara.tara.ui.education.adapter.CategoryWithEducationsAdapter
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.education.EducationViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class EducationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEducationBinding
    private val viewModel: EducationViewModel by viewModels()
    private lateinit var categoryAdapter: CategoryWithEducationsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEducationBinding.inflate(layoutInflater)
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

        setupUI()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupUI() {
        binding.toolbar.apply {
            title = "Edukasi Kesehatan"
            setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
        }

        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshData()
        }

        // Set refresh colors
        binding.swipeRefresh.setColorSchemeResources(
            android.R.color.holo_blue_bright,
            android.R.color.holo_green_light,
            android.R.color.holo_orange_light,
            android.R.color.holo_red_light
        )
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryWithEducationsAdapter(
            onEducationClick = { education ->
                // Navigate to EducationDetailActivity
                val intent = Intent(this, EducationDetailActivity::class.java)
                intent.putExtra(EducationDetailActivity.EXTRA_EDUCATION_SLUG, education.slug)
                startActivity(intent)
            },
            onSeeAllClick = { category ->
                // Navigate to EducationListActivity
                val intent = Intent(this, EducationListActivity::class.java)
                intent.putExtra(EducationListActivity.EXTRA_CATEGORY_SLUG, category.slug)
                intent.putExtra(EducationListActivity.EXTRA_CATEGORY_NAME, category.name)
                startActivity(intent)
            }
        )

        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(this@EducationActivity)
            adapter = categoryAdapter
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.categoriesWithEducations.collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        // Hanya tampilkan progress bar jika bukan dari swipe refresh
                        if (!binding.swipeRefresh.isRefreshing) {
                            binding.progressBar.visibility = View.VISIBLE
                        }
                        binding.rvCategories.visibility = View.GONE
                        binding.layoutEmpty.root.visibility = View.GONE
                    }
                    is Resource.Success -> {
                        binding.progressBar.visibility = View.GONE

                        val categories = result.data
                        if (!categories.isNullOrEmpty()) {
                            binding.rvCategories.visibility = View.VISIBLE
                            binding.layoutEmpty.root.visibility = View.GONE
                            categoryAdapter.submitList(categories)
                        } else {
                            binding.rvCategories.visibility = View.GONE
                            binding.layoutEmpty.root.visibility = View.VISIBLE
                        }
                    }
                    is Resource.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.rvCategories.visibility = View.GONE
                        binding.layoutEmpty.root.visibility = View.VISIBLE
                        Toast.makeText(this@EducationActivity, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        lifecycleScope.launch {
            viewModel.isRefreshing.collect { isRefreshing ->
                binding.swipeRefresh.isRefreshing = isRefreshing
            }
        }
    }
}