package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Notification(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("message")
    val message: String,

    @SerializedName("read_at")
    val readAt: String?,

    @SerializedName("link")
    val link: String?,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
) {
    val isRead: Boolean
        get() = readAt != null
}

data class NotificationResponse(
    @SerializedName("data")
    val data: List<Notification>,

    @SerializedName("links")
    val links: Links,

    @SerializedName("meta")
    val meta: Meta
)

data class MarkAsReadResponse(
    @SerializedName("message")
    val message: String
)
