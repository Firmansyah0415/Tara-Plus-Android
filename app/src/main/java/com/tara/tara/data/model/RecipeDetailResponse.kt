package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class RecipeDetailResponse(
    @SerializedName("data")
    val data: Recipe
)
