package com.tara.tara.data.remote.api

import com.tara.tara.data.model.PaginatedResponse
import com.tara.tara.data.model.Recipe
import com.tara.tara.data.model.RecipeCategory
import com.tara.tara.data.model.RecipeDetailResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApiService {

    /**
     * FUNGSI BARU (Paling Penting): Untuk mengambil daftar kategori
     * beserta resep-resep di dalamnya. Ini yang akan digunakan di RecipeActivity.
     */
    @GET("recipe-categories")
    suspend fun getCategoriesWithRecipes(): Response<PaginatedResponse<RecipeCategory>>

    /**
     * Mengambil daftar semua resep dengan paginasi.
     */
    @GET("recipes")
    suspend fun getRecipes(
        @Query("search") search: String? = null,
        @Query("category_slug") categorySlug: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginatedResponse<Recipe>>

    @GET("recipe-categories/{slug}")
    suspend fun getRecipesByCategory(
        @Path("slug") categorySlug: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 20
    ): Response<PaginatedResponse<Recipe>>

    /**
     * Mengambil detail satu resep berdasarkan slug.
     */
    @GET("recipes/{slug}")
    suspend fun getRecipeDetail(
        @Path("slug") slug: String
    ): Response<RecipeDetailResponse>
}