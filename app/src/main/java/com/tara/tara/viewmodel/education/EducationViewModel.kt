package com.tara.tara.viewmodel.education

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.EducationCategory
import com.tara.tara.data.repository.EducationRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EducationViewModel @Inject constructor(
    private val repository: EducationRepository
) : ViewModel() {

    private val _categoriesWithEducations = MutableStateFlow<Resource<List<EducationCategory>>>(Resource.Loading())
    val categoriesWithEducations: StateFlow<Resource<List<EducationCategory>>> = _categoriesWithEducations.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadCategoriesWithEducations()
    }

    fun loadCategoriesWithEducations() {
        viewModelScope.launch {
            repository.getCategoriesWithEducations().collect { result ->
                _categoriesWithEducations.value = result
                // Set refreshing false ketika data sudah dimuat (success atau error)
                if (result !is Resource.Loading) {
                    _isRefreshing.value = false
                }
            }
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            // Panggil loadCategoriesWithEducations yang sudah menangani _isRefreshing
            loadCategoriesWithEducations()
        }
    }
}