package com.tara.tara.viewmodel.recipe

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Recipe
import com.tara.tara.data.repository.RecipeRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeListViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    private val _recipes = MutableLiveData<Resource<List<Recipe>>>()
    val recipes: LiveData<Resource<List<Recipe>>> = _recipes

    // Properti untuk manajemen pagination
    private var currentPage = 1
    private var isLastPage = false
    private var isLoading = false
    private var currentCategorySlug: String? = null

    // Fungsi ini sekarang memanggil fungsi fetch internal
    fun getRecipesByCategory(categorySlug: String) {
        fetchRecipes(categorySlug, isRefresh = true)
    }

    // BARU: Fungsi untuk memuat halaman selanjutnya
    fun loadMoreRecipes() {
        currentCategorySlug?.let { slug ->
            fetchRecipes(slug, isRefresh = false)
        }
    }

    // BARU: Logika utama untuk mengambil data dengan "gerbang" isLoading
    private fun fetchRecipes(categorySlug: String, isRefresh: Boolean) {
        // Hentikan jika sedang loading atau sudah di halaman terakhir
        if (isLoading || (isLastPage && !isRefresh)) return

        // Jika ini refresh, reset state
        if (isRefresh) {
            currentPage = 1
            isLastPage = false
            currentCategorySlug = categorySlug
        }

        viewModelScope.launch {
            isLoading = true // Kunci gerbangnya
            // Tampilkan loading utama hanya saat refresh/panggilan pertama
            if (isRefresh) {
                _recipes.postValue(Resource.Loading())
            }

            recipeRepository.getRecipesByCategory(categorySlug, currentPage).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        val response = result.data!!
                        // Cek apakah ini halaman terakhir
                        isLastPage = response.meta?.currentPage == response.meta?.lastPage

                        // Ambil daftar yang sudah ada
                        val currentList = if (isRefresh) emptyList() else (_recipes.value as? Resource.Success)?.data ?: emptyList()
                        // Gabungkan daftar lama dengan yang baru
                        val newList = currentList + response.data

                        _recipes.postValue(Resource.Success(newList))
                        currentPage++ // Naikkan nomor halaman untuk panggilan berikutnya
                    }
                    is Resource.Error -> {
                        _recipes.postValue(Resource.Error(result.message ?: "Terjadi kesalahan"))
                    }
                    is Resource.Loading -> {} // Abaikan
                }
            }
            isLoading = false // Buka kembali gerbangnya
        }
    }
}