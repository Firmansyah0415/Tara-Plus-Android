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
class RecipeDetailViewModel @Inject constructor(
    private val repository: RecipeRepository
) : ViewModel() {

    private val _recipeDetail = MutableLiveData<Resource<Recipe>>()
    val recipeDetail: LiveData<Resource<Recipe>> = _recipeDetail

    // Menggunakan 'slug' (String) untuk mengambil detail, bukan 'id'
    fun getRecipeDetail(slug: String) {
        viewModelScope.launch {
            // Memanggil fungsi repository yang sudah diperbaiki
            repository.getRecipeDetail(slug).collect { result ->
                _recipeDetail.value = result
            }
        }
    }
}