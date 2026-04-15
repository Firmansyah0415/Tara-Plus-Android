package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Message(
    @SerializedName("id")
    val id: Int,

    @SerializedName("consultation_id")
    val consultationId: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("body")
    val body: String,

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String
)

data class MessageResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("data")
    val data: Message
)
