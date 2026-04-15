package com.tara.tara.ui.recipe

import android.os.Build
import android.os.Bundle
import android.text.Html
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.bumptech.glide.Glide
import com.tara.tara.R
import com.tara.tara.data.model.Recipe
import com.tara.tara.databinding.ActivityRecipeDetailBinding
import com.tara.tara.util.Resource
import com.tara.tara.viewmodel.recipe.RecipeDetailViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlin.getValue

@AndroidEntryPoint
class RecipeDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeDetailBinding
    private val viewModel: RecipeDetailViewModel by viewModels()

    companion object {
        const val EXTRA_RECIPE_SLUG = "recipe_slug"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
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
        observeViewModel()

        val recipeSlug = intent.getStringExtra(EXTRA_RECIPE_SLUG)
        if (recipeSlug != null) {
            viewModel.getRecipeDetail(recipeSlug)
        } else {
            Toast.makeText(this, "Resep tidak valid.", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun observeViewModel() {
        viewModel.recipeDetail.observe(this) { result ->
            when (result) {
                is Resource.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    binding.contentLayout.visibility = View.GONE
                }
                is Resource.Success -> {
                    binding.progressBar.visibility = View.GONE
                    binding.contentLayout.visibility = View.VISIBLE
                    result.data?.let { displayRecipeDetail(it) }
                }
                is Resource.Error -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun displayRecipeDetail(recipe: Recipe) {
        binding.apply {
            toolbar.title = recipe.title
            tvTitle.text = recipe.title
            tvDescription.text = recipe.description ?: "Tidak ada deskripsi."

            // **PERBAIKAN 1: Menampilkan Waktu Persiapan dan Memasak secara terpisah**
            preparationTime.text = recipe.prepTime?.let { "$it menit" } ?: "-"
            cookingTime.text = recipe.cookTime?.let { "$it menit" } ?: "-"

            // Menampilkan porsi
            tvServings.text = recipe.servings ?: "-"

            // **PERBAIKAN 2: Parsing HTML untuk Bahan dan Instruksi**
            // Kode ini sudah benar, kita pertahankan
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                tvIngredients.text = Html.fromHtml(recipe.ingredients, Html.FROM_HTML_MODE_COMPACT)
                tvInstructions.text = Html.fromHtml(recipe.instructions, Html.FROM_HTML_MODE_COMPACT)
            } else {
                @Suppress("DEPRECATION")
                tvIngredients.text = Html.fromHtml(recipe.ingredients)
                @Suppress("DEPRECATION")
                tvInstructions.text = Html.fromHtml(recipe.instructions)
            }

            // Memuat gambar resep menggunakan Glide
            Glide.with(this@RecipeDetailActivity)
                .load(recipe.image)
                .placeholder(R.drawable.food_image_placeholder) // Ganti dengan placeholder Anda
                .error(R.drawable.food_image_placeholder)       // Ganti dengan gambar error Anda
                .into(ivRecipe)
        }
    }
}