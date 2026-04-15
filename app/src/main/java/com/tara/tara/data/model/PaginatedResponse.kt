package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class PaginatedResponse<T>(
    @SerializedName("data")
    val data: List<T>,

    // TAMBAHKAN DUA PROPERTI DI BAWAH INI
    @SerializedName("links")
    val links: PaginationLinks?,

    @SerializedName("meta")
    val meta: PaginationMeta?
)
