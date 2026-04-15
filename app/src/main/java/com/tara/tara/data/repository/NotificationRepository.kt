package com.tara.tara.data.repository

import com.tara.tara.data.model.MarkAsReadResponse
import com.tara.tara.data.model.NotificationResponse
import com.tara.tara.data.remote.api.NotificationApiService
import retrofit2.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepository @Inject constructor(
    private val apiService: NotificationApiService
) {

    suspend fun getNotifications(page: Int = 1): Response<NotificationResponse> {
        return apiService.getNotifications(page)
    }

    suspend fun markAllAsRead(): Response<MarkAsReadResponse> {
        return apiService.markAllAsRead()
    }

    suspend fun deleteNotification(id: Int): Response<Unit> {
        return apiService.deleteNotification(id)
    }
}