package com.tara.tara.data.remote.api

import com.tara.tara.data.model.MarkAsReadResponse
import com.tara.tara.data.model.NotificationResponse
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface NotificationApiService {

    @GET("notifications")
    suspend fun getNotifications(
        @Query("page") page: Int = 1
    ): Response<NotificationResponse>

    @POST("notifications/mark-as-read")
    suspend fun markAllAsRead(): Response<MarkAsReadResponse>

    @DELETE("notifications/{id}")
    suspend fun deleteNotification(
        @Path("id") id: Int
    ): Response<Unit>
}