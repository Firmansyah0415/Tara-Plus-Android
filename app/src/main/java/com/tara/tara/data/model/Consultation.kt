package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Consultation(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int,

    @SerializedName("subject")
    val subject: String,

    @SerializedName("status")
    val status: String, // "open", "closed"

    @SerializedName("created_at")
    val createdAt: String,

    @SerializedName("updated_at")
    val updatedAt: String,

    @SerializedName("messages")
    val messages: List<Message>? = null
)

data class ConsultationListResponse(
    @SerializedName("data")
    val data: List<Consultation>,

    @SerializedName("links")
    val links: PaginationLinks,

    @SerializedName("meta")
    val meta: PaginationMeta
)

data class ConsultationResponse(
    @SerializedName("data")
    val data: Consultation
)
