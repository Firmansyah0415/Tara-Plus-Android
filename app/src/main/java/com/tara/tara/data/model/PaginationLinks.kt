package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class PaginationLinks(
    @SerializedName("first")
    val first: String?,

    @SerializedName("last")
    val last: String?,

    @SerializedName("prev")
    val prev: String?,

    @SerializedName("next")
    val next: String?
)

data class PaginationMeta(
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