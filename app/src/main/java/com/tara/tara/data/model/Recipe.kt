package com.tara.tara.data.model

import com.google.gson.annotations.SerializedName

data class Recipe(
    @SerializedName("id")
    val id: Long,

    @SerializedName("title")
    val title: String,

    @SerializedName("slug")
    val slug: String,

    @SerializedName("image")
    val image: String?,

    @SerializedName("description")
    val description: String?,

    @SerializedName("ingredients")
    val ingredients: String,

    @SerializedName("instructions")
    val instructions: String,

    @SerializedName("prep_time")
    val prepTime: Int?,

    @SerializedName("cook_time")
    val cookTime: Int?,

    @SerializedName("servings")
    val servings: String?,

    @SerializedName("recipe_category_id")
    val recipeCategoryId: Long?
)