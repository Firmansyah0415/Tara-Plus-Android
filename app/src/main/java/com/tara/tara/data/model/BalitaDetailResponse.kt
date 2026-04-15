package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class BalitaDetailResponse(
    @SerializedName("data")
    val data: BalitaDetail
)

data class BalitaDetail(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("date_of_birth")
    val dateOfBirth: String,

    @SerializedName("gender")
    val gender: String,

    @SerializedName("address")
    val address: String,

    @SerializedName("parent")
    val parent: Parent?,

    @SerializedName("first_measurement")
    val firstMeasurement: Measurement?,

    @SerializedName("last_measurement")
    val lastMeasurement: Measurement?,

    @SerializedName("measurements")
    val measurements: List<Measurement>
)
