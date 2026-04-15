package com.tara.tara.viewmodel.balita

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.BalitaDetailResponse
import com.tara.tara.data.repository.BalitaRepository
import com.tara.tara.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BalitaDetailViewModel @Inject constructor(
    private val repository: BalitaRepository
) : ViewModel() {

    private val _balitaDetail = MutableStateFlow<Resource<BalitaDetailResponse>>(Resource.Loading())
    val balitaDetail: StateFlow<Resource<BalitaDetailResponse>> = _balitaDetail.asStateFlow()

    fun loadBalitaDetail(id: Int) {
        viewModelScope.launch {
            repository.getBalitaDetail(id).collect { resource ->
                _balitaDetail.value = resource
            }
        }
    }
}