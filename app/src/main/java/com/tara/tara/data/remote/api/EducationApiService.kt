package com.tara.tara.data.remote.api

import com.tara.tara.data.model.EducationCategoryResponse
import com.tara.tara.data.model.EducationDetailResponse
import com.tara.tara.data.model.EducationPaginationResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface EducationApiService {

    // Endpoint untuk mendapatkan categories dengan education_posts
    @GET("education")
    suspend fun getCategoriesWithEducations(): Response<EducationCategoryResponse>

    // Endpoint untuk mendapatkan education berdasarkan kategori
    @GET("education/categories/{categorySlug}")
    suspend fun getEducationsByCategory(
        @Path("categorySlug") categorySlug: String,
        @Query("page") page: Int
    ): Response<EducationPaginationResponse>

    // Endpoint untuk detail education (jika ada)
    @GET("education/posts/{slug}")
    suspend fun getEducationDetail(
        @Path("slug") slug: String
    ): Response<EducationDetailResponse>
}