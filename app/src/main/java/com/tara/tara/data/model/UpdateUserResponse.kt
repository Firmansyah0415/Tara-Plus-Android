package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

// Model ini KHUSUS untuk menangani respons dari API update profil
data class UpdateUserResponse(
    @SerializedName("message")
    val message: String,

    @SerializedName("user")
    val user: User
)