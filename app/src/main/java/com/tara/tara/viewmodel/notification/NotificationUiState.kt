package com.tara.tara.viewmodel.notification

import com.tara.tara.data.model.Notification

data class NotificationUiState(
    val isLoading: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)