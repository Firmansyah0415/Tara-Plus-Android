package com.tara.tara.viewmodel.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tara.tara.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationViewModel @Inject constructor(
    private val repository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null
            )

            try {
                val response = repository.getNotifications()
                if (response.isSuccessful) {
                    val notificationResponse = response.body()
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        notifications = notificationResponse?.data ?: emptyList(),
                        errorMessage = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat notifikasi: ${response.message()}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            try {
                val response = repository.markAllAsRead()
                if (response.isSuccessful) {
                    // Update local state to mark all as read
                    val updatedNotifications = _uiState.value.notifications.map { notification ->
                        notification.copy(readAt = "read")
                    }

                    _uiState.value = _uiState.value.copy(
                        notifications = updatedNotifications,
                        successMessage = "Semua notifikasi ditandai telah dibaca"
                    )

                    // Clear success message after showing
                    clearMessages()
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Gagal menandai notifikasi: ${response.message()}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }

    fun deleteNotification(notificationId: Int) {
        viewModelScope.launch {
            try {
                val response = repository.deleteNotification(notificationId)
                if (response.isSuccessful) {
                    // Remove notification from local state
                    val updatedNotifications = _uiState.value.notifications.filter {
                        it.id != notificationId
                    }

                    _uiState.value = _uiState.value.copy(
                        notifications = updatedNotifications,
                        successMessage = "Notifikasi berhasil dihapus"
                    )

                    // Clear success message after showing
                    clearMessages()
                } else {
                    _uiState.value = _uiState.value.copy(
                        errorMessage = "Gagal menghapus notifikasi: ${response.message()}"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }

    private fun clearMessages() {
        viewModelScope.launch {
            kotlinx.coroutines.delay(100) // Small delay to ensure message is shown
            _uiState.value = _uiState.value.copy(
                successMessage = null,
                errorMessage = null
            )
        }
    }
}