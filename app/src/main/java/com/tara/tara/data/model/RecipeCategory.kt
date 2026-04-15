package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class RecipeCategory(
    @SerializedName("id")
    val id: Long,

    @SerializedName("name")
    val name: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("recipes")
    val recipes: List<Recipe>
)
