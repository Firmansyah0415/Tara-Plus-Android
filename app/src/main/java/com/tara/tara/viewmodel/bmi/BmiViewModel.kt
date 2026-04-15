package com.tara.tara.viewmodel.bmi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.local.BmiHistory
import com.tara.tara.data.repository.BmiRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BmiViewModel @Inject constructor(
    private val repository: BmiRepository // Gunakan Repository, bukan DAO
) : ViewModel() {

    val allHistory = repository.getAllHistory().asLiveData()

    fun saveHistory(history: BmiHistory) {
        viewModelScope.launch {
            // Panggil fungsi di repository
            repository.saveHistory(history)
        }
    }

    fun deleteHistory(history: BmiHistory) {
        viewModelScope.launch {
            repository.deleteHistory(history)
        }
    }
}