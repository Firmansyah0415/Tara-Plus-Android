package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class ValidationErrorResponse(
    @SerializedName("message")
    val message: String,
    @SerializedName("errors")
    val errors: Map<String, List<String>>
)
