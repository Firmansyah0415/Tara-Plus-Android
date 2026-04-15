package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Balita(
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
    val parent: Parent,

    // BARU: Tambahkan objek untuk pengukuran pertama dan terakhir
    // Dibuat nullable (?) untuk mengantisipasi jika balita belum punya data pengukuran
    @SerializedName("first_measurement")
    val firstMeasurement: Measurement?,

    @SerializedName("last_measurement")
    val lastMeasurement: Measurement?
)

// Model Parent dan BalitaResponse bisa tetap sama
data class Parent(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String
)

data class BalitaResponse(
    @SerializedName("data")
    val data: List<Balita>,

    @SerializedName("links")
    val links: Links,

    @SerializedName("meta")
    val meta: Meta
)

data class Links(
    @SerializedName("first")
    val first: String?,

    @SerializedName("last")
    val last: String?,

    @SerializedName("prev")
    val prev: String?,

    @SerializedName("next")
    val next: String?
)

data class Meta(
    @SerializedName("current_page")
    val currentPage: Int,

    @SerializedName("from")
    val from: Int?,

    @SerializedName("last_page")
    val lastPage: Int,

    @SerializedName("per_page")
    val perPage: Int,

    @SerializedName("to")
    val to: Int?,

    @SerializedName("total")
    val total: Int
)