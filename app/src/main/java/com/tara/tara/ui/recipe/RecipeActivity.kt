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
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.tara.tara.R
import com.tara.tara.databinding.ActivityRecipeBinding
import com.tara.tara.ui.recipe.adapter.CategoryWithRecipesAdapter
import com.tara.tara.ui.recipe.adapter.RecipeSearchAdapter
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.recipe.RecipeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.getValue

@AndroidEntryPoint
class RecipeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeBinding
    private val viewModel: RecipeViewModel by viewModels()
    private lateinit var categoryAdapter: CategoryWithRecipesAdapter
    private lateinit var searchAdapter: RecipeSearchAdapter

    private var searchJob: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeBinding.inflate(layoutInflater)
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
        setupSearchAdapter()
        setupSearch()
        observeViewModel()
        setupRefreshListener()

        viewModel.loadCategoriesWithRecipes()
    }

    override fun onResume() {
        super.onResume()
        // Only reload if search is not active
        if (binding.etSearch.text.isNullOrBlank()) {
            viewModel.loadCategoriesWithRecipes()
        }
    }

    private fun setupUI() {
        binding.recipeToolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupRecyclerView() {
        categoryAdapter = CategoryWithRecipesAdapter(
            onRecipeClick = { recipe ->
                navigateToDetail(recipe.slug)
            },
            onSeeAllClick = { category ->
                navigateToList(category.slug, category.name)
            }
        )
        binding.rvCategories.apply {
            layoutManager = LinearLayoutManager(this@RecipeActivity)
            adapter = categoryAdapter
        }
    }

    private fun setupSearchAdapter() {
        searchAdapter = RecipeSearchAdapter { recipe ->
            navigateToDetail(recipe.slug)
        }
        binding.rvSearchResults.apply {
            layoutManager = GridLayoutManager(this@RecipeActivity, 2)
            adapter = searchAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { editable ->
            val query = editable.toString().trim()

            searchJob?.cancel()

            if (query.isNotBlank()) {
                searchJob = lifecycleScope.launch {
                    delay(500) // Debounce delay
                    viewModel.searchRecipes(query)
                }
            } else {
                binding.searchProgressBar.visibility = View.GONE
                binding.rvSearchResults.visibility = View.GONE
                binding.searchEmptyState.visibility = View.GONE
                binding.rvCategories.visibility = View.VISIBLE
                searchAdapter.submitList(emptyList())
            }
        }
    }

    private fun setupRefreshListener() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.refreshData()
        }
    }

    private fun navigateToDetail(recipeSlug: String) {
        val intent = Intent(this, RecipeDetailActivity::class.java).apply {
            putExtra(RecipeDetailActivity.EXTRA_RECIPE_SLUG, recipeSlug)
        }
        startActivity(intent)
    }

    private fun navigateToList(categorySlug: String, categoryName: String) {
        val intent = Intent(this, RecipeListActivity::class.java).apply {
            putExtra(RecipeListActivity.EXTRA_CATEGORY_SLUG, categorySlug)
            putExtra(RecipeListActivity.EXTRA_CATEGORY_NAME, categoryName)
        }
        startActivity(intent)
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {

                // Kontrol swipe refresh
                launch {
                    viewModel.isRefreshing.collect { isRefreshing ->
                        binding.swipeRefreshLayout.isRefreshing = isRefreshing
                    }
                }

                // Kontrol data kategori utama
                launch {
                    viewModel.categoriesWithRecipes.collect { result ->
                        when (result) {
                            is Resource.Loading -> {
                                val isSearching = binding.etSearch.text?.isNotBlank() == true
                                if (!isSearching) {
                                    binding.progressBar.visibility =
                                        if (categoryAdapter.itemCount == 0) View.VISIBLE else View.GONE
                                    binding.rvCategories.visibility =
                                        if (categoryAdapter.itemCount == 0) View.GONE else View.VISIBLE
                                    binding.searchEmptyState.visibility = View.GONE
                                }
                            }
                            is Resource.Success -> {
                                binding.progressBar.visibility = View.GONE
                                categoryAdapter.submitList(result.data ?: emptyList())
                                val isSearching = binding.etSearch.text?.isNotBlank() == true
                                binding.rvCategories.visibility = if (isSearching) View.GONE else View.VISIBLE
                                if (!isSearching) {
                                    binding.searchEmptyState.visibility = View.GONE
                                }
                            }
                            is Resource.Error -> {
                                binding.progressBar.visibility = View.GONE
                                val isSearching = binding.etSearch.text?.isNotBlank() == true
                                if (!isSearching) {
                                    binding.rvCategories.visibility = View.GONE
                                    binding.searchEmptyState.visibility = View.GONE
                                    Toast.makeText(
                                        this@RecipeActivity,
                                        result.message,
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                }

                // Kontrol search results
                launch {
                    viewModel.searchResults.collect { result ->
                        when (result) {
                            is Resource.Loading -> {
                                binding.searchProgressBar.visibility = View.VISIBLE
                                binding.rvSearchResults.visibility = View.GONE
                                binding.searchEmptyState.visibility = View.GONE
                                binding.rvCategories.visibility = View.GONE
                            }
                            is Resource.Success -> {
                                binding.searchProgressBar.visibility = View.GONE
                                val recipes = result.data ?: emptyList()
                                if (recipes.isNotEmpty()) {
                                    searchAdapter.submitList(recipes)
                                    binding.rvSearchResults.visibility = View.VISIBLE
                                    binding.searchEmptyState.visibility = View.GONE
                                    binding.rvCategories.visibility = View.GONE
                                } else {
                                    binding.rvSearchResults.visibility = View.GONE
                                    binding.searchEmptyState.visibility = View.VISIBLE
                                    binding.rvCategories.visibility = View.GONE
                                }
                            }
                            is Resource.Error -> {
                                binding.searchProgressBar.visibility = View.GONE
                                binding.rvSearchResults.visibility = View.GONE
                                binding.searchEmptyState.visibility = View.VISIBLE
                                binding.rvCategories.visibility = View.GONE
                                Toast.makeText(
                                    this@RecipeActivity,
                                    result.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                }
            }
        }
    }
}