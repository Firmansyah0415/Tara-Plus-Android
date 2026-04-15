package com.tara.tara.viewmodel.consultation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.model.Consultation
import com.tara.tara.data.repository.ConsultationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConsultationViewModel @Inject constructor(
    private val repository: ConsultationRepository
) : ViewModel() {

    // Consultation list state
    private val _consultations = MutableStateFlow<List<Consultation>>(emptyList())
    val consultations: StateFlow<List<Consultation>> = _consultations.asStateFlow()

    // Consultation detail state
    private val _consultationDetail = MutableStateFlow<Consultation?>(null)
    val consultationDetail: StateFlow<Consultation?> = _consultationDetail.asStateFlow()

    // Loading state
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Error state
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Success states
    private val _consultationCreated = MutableStateFlow(false)
    val consultationCreated: StateFlow<Boolean> = _consultationCreated.asStateFlow()

    private val _messageAdded = MutableStateFlow(false)
    val messageAdded: StateFlow<Boolean> = _messageAdded.asStateFlow()

    private val _consultationDeleted = MutableStateFlow(false)
    val consultationDeleted: StateFlow<Boolean> = _consultationDeleted.asStateFlow()

    // Pagination state
    private val _currentPage = MutableStateFlow(1)
    private val _hasMorePages = MutableStateFlow(true)
    val hasMorePages: StateFlow<Boolean> = _hasMorePages.asStateFlow()

    fun loadConsultations(page: Int = 1) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val response = repository.getConsultations(page)

                if (response.isSuccessful) {
                    response.body()?.let { consultationResponse ->
                        if (page == 1) {
                            _consultations.value = consultationResponse.data
                        } else {
                            _consultations.value = _consultations.value + consultationResponse.data
                        }

                        _currentPage.value = consultationResponse.meta.currentPage
                        _hasMorePages.value = consultationResponse.meta.currentPage < consultationResponse.meta.lastPage
                    }
                } else {
                    _error.value = "Gagal memuat daftar konsultasi: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi kesalahan: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadMoreConsultations() {
        if (_hasMorePages.value && !_isLoading.value) {
            loadConsultations(_currentPage.value + 1)
        }
    }

    fun createConsultation(subject: String, body: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _consultationCreated.value = false

                val response = repository.createConsultation(subject, body)

                if (response.isSuccessful) {
                    _consultationCreated.value = true
                    // Refresh consultation list
                    loadConsultations()
                } else {
                    _error.value = "Gagal membuat konsultasi: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi kesalahan: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadConsultationDetail(id: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null

                val response = repository.getConsultationDetail(id)

                if (response.isSuccessful) {
                    response.body()?.let { consultationResponse ->
                        _consultationDetail.value = consultationResponse.data
                    }
                } else {
                    _error.value = "Gagal memuat detail konsultasi: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi kesalahan: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun replyToConsultation(consultationId: Int, body: String) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _messageAdded.value = false

                val response = repository.replyToConsultation(consultationId, body)

                if (response.isSuccessful) {
                    _messageAdded.value = true
                } else {
                    _error.value = "Gagal mengirim pesan: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi kesalahan: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteConsultation(id: Int) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                _error.value = null
                _consultationDeleted.value = false

                val response = repository.deleteConsultation(id)

                if (response.isSuccessful) {
                    _consultationDeleted.value = true
                    // Remove consultation from current list
                    _consultations.value = _consultations.value.filter { it.id != id }
                } else {
                    _error.value = "Gagal menghapus konsultasi: ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "Terjadi kesalahan: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun resetConsultationCreated() {
        _consultationCreated.value = false
    }

    fun resetMessageAdded() {
        _messageAdded.value = false
    }

    fun resetConsultationDeleted() {
        _consultationDeleted.value = false
    }

    fun refreshConsultations() {
        loadConsultations(1)
    }
}