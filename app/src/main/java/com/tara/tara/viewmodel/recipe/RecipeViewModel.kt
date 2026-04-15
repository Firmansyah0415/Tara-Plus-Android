package com.tara.tara.viewmodel.recipe

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Recipe
import com.tara.tara.data.model.RecipeCategory
import com.tara.tara.data.repository.RecipeRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecipeViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository
) : ViewModel() {

    // State untuk data utama (kategori dan resepnya)
    private val _categoriesWithRecipes = MutableStateFlow<Resource<List<RecipeCategory>>>(Resource.Loading())
    val categoriesWithRecipes: StateFlow<Resource<List<RecipeCategory>>> = _categoriesWithRecipes.asStateFlow()

    // State KHUSUS untuk mengontrol ikon SwipeRefreshLayout
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    // State untuk search results
    private val _searchResults = MutableStateFlow<Resource<List<Recipe>>>(Resource.Success(emptyList()))
    val searchResults: StateFlow<Resource<List<Recipe>>> = _searchResults.asStateFlow()

    fun searchRecipes(query: String) {
        viewModelScope.launch {
            if (query.isNotBlank()) {
                _searchResults.value = Resource.Loading()
                recipeRepository.searchRecipes(query).collect { result ->
                    _searchResults.value = result
                }
            } else {
                _searchResults.value = Resource.Success(emptyList())
            }
        }
    }

    init {
        loadData()
    }

    /**
     * Fungsi publik yang dipanggil oleh SwipeRefreshLayout.
     */
    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true // 1. Tampilkan ikon refresh

            recipeRepository.getCategoriesWithRecipes().collect { result ->
                _categoriesWithRecipes.value = result
                // Hide refresh indicator when we get success or error (not loading)
                if (result !is Resource.Loading) {
                    _isRefreshing.value = false
                }
            }
        }
    }

    private fun loadData() {
        viewModelScope.launch {
            if (_categoriesWithRecipes.value !is Resource.Success ||
                (_categoriesWithRecipes.value as? Resource.Success)?.data.isNullOrEmpty()) {
                _categoriesWithRecipes.value = Resource.Loading()
            }

            recipeRepository.getCategoriesWithRecipes().collect { result ->
                _categoriesWithRecipes.value = result
            }
        }
    }

    fun loadCategoriesWithRecipes() {
        loadData()
    }
}