package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Measurement(
    @SerializedName("id")
    val id: Int,

    // Dibuat nullable (?) karena tidak semua respons API memilikinya
    @SerializedName("balita_id")
    val balitaId: Int?,

    @SerializedName("measurement_date")
    val measurementDate: String,

    @SerializedName("height")
    val height: String,

    @SerializedName("weight")
    val weight: String,

    @SerializedName("arm_circumference")
    val armCircumference: String,

    @SerializedName("head_circumference")
    val headCircumference: String,

    // Dibuat nullable (?) karena tidak semua respons API memilikinya
    @SerializedName("created_at")
    val createdAt: String?,

    @SerializedName("updated_at")
    val updatedAt: String?
)
