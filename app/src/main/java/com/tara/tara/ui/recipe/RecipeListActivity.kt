package com.tara.tara.ui.recipe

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
import com.tara.tara.databinding.ActivityRecipeListBinding
import com.tara.tara.ui.recipe.adapter.RecipeListAdapter
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.recipe.RecipeListViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class RecipeListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeListBinding
    private val viewModel: RecipeListViewModel by viewModels()
    private lateinit var recipeAdapter: RecipeListAdapter

    private var categorySlug: String? = null
    private var categoryName: String? = null

    companion object {
        const val EXTRA_CATEGORY_SLUG = "EXTRA_CATEGORY_SLUG"
        const val EXTRA_CATEGORY_NAME = "EXTRA_CATEGORY_NAME"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeListBinding.inflate(layoutInflater)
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

        // Get data from intent
        categorySlug = intent.getStringExtra(EXTRA_CATEGORY_SLUG)
        categoryName = intent.getStringExtra(EXTRA_CATEGORY_NAME) ?: "Resep"

        setupUI()
        setupRecyclerView()
        observeViewModel()

        // Load recipes based on category
        categorySlug?.let { slug ->
            // Kode ini hanya akan berjalan jika categorySlug tidak null
            viewModel.getRecipesByCategory(slug)
        } ?: run {
            // Kode ini berjalan jika categorySlug null
            Toast.makeText(this, "Kategori tidak valid", Toast.LENGTH_SHORT).show()
            finish() // Tutup activity karena tidak ada slug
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
                // Panggil ViewModel hanya jika slug tidak null
                viewModel.getRecipesByCategory(slug)
            }
        }
    }

    private fun setupRecyclerView() {
        recipeAdapter = RecipeListAdapter { recipe ->
            val intent = Intent(this, RecipeDetailActivity::class.java)
            intent.putExtra(RecipeDetailActivity.EXTRA_RECIPE_SLUG, recipe.slug)
            startActivity(intent)
        }

        binding.rvRecipes.apply {
            layoutManager = GridLayoutManager(this@RecipeListActivity, 2)
            adapter = recipeAdapter
            setHasFixedSize(true)

            // BARU: Tambahkan OnScrollListener untuk pagination
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val layoutManager = recyclerView.layoutManager as GridLayoutManager
                    val visibleItemCount = layoutManager.childCount
                    val totalItemCount = layoutManager.itemCount
                    val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                    // Cek jika sudah scroll mendekati akhir daftar
                    if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                        viewModel.loadMoreRecipes() // Panggil ViewModel untuk muat halaman berikutnya
                    }
                }
            })
        }
    }

    private fun observeViewModel() {
        viewModel.recipes.observe(this) { result ->
            binding.swipeRefresh.isRefreshing = false

            when (result) {
                is Resource.Loading -> {
                    // Hanya tampilkan progress bar utama jika daftar masih kosong
                    if (recipeAdapter.currentList.isEmpty()) {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.rvRecipes.visibility = View.GONE
                        binding.tvEmpty.visibility = View.GONE
                    }
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    val recipes = result.data
                    if (!recipes.isNullOrEmpty()) {
                        binding.rvRecipes.visibility = View.VISIBLE
                        binding.tvEmpty.visibility = View.GONE
                        recipeAdapter.submitList(recipes)
                    } else {
                        // Tampilkan empty state hanya jika daftar benar-benar kosong
                        if (recipeAdapter.currentList.isEmpty()) {
                            binding.rvRecipes.visibility = View.GONE
                            binding.tvEmpty.visibility = View.VISIBLE
                        }
                    }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    // Tampilkan empty state hanya jika daftar masih kosong
                    if (recipeAdapter.currentList.isEmpty()) {
                        binding.rvRecipes.visibility = View.GONE
                        binding.tvEmpty.visibility = View.VISIBLE
                    }
                }
            }
        }
    }
}