package com.tara.tara.data.repository

import android.util.Log
import com.tara.tara.data.model.Education
import com.tara.tara.data.model.EducationCategory
import com.tara.tara.data.model.EducationPaginationResponse
import com.tara.tara.data.remote.api.EducationApiService
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EducationRepository @Inject constructor(
    private val apiService: EducationApiService
) {

    fun getCategoriesWithEducations(): Flow<Resource<List<EducationCategory>>> = flow {
        try {
            emit(Resource.Loading())

            val response = apiService.getCategoriesWithEducations()

            Log.d("EducationRepo", "Categories API Response Code: ${response.code()}")

            if (response.isSuccessful) {
                val body = response.body()
                val categories = body?.data ?: emptyList()

                Log.d("EducationRepo", "Categories count: ${categories.size}")

                // Filter categories yang memiliki education_posts
                val categoriesWithPosts = categories.filter { it.educationPosts.isNotEmpty() }

                Log.d("EducationRepo", "Categories with posts: ${categoriesWithPosts.size}")

                emit(Resource.Success(categoriesWithPosts))
            } else {
                Log.e("EducationRepo", "Categories API Error: ${response.code()} - ${response.message()}")
                emit(Resource.Error("Network error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("EducationRepo", "Categories Exception: ${e.message}", e)
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        }
    }

    fun getEducationsByCategory(categorySlug: String, page: Int): Flow<Resource<EducationPaginationResponse>> = flow {
        try {
            emit(Resource.Loading())
            Log.d("EducationRepo", "Getting educations for category: $categorySlug, page: $page")

            // Teruskan parameter 'page' ke panggilan API
            val response = apiService.getEducationsByCategory(categorySlug, page)

            Log.d("EducationRepo", "Category API Response Code: ${response.code()}")
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    // Kembalikan seluruh objek EducationPaginationResponse
                    emit(Resource.Success(body))
                } else {
                    emit(Resource.Error("Response body is null"))
                }
            } else {
                Log.e("EducationRepo", "Category API Error: ${response.code()} - ${response.message()}")
                emit(Resource.Error("Network error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("EducationRepo", "Category Exception: ${e.message}", e)
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        }
    }

    fun getEducationDetail(slug: String): Flow<Resource<Education>> = flow {
        try {
            emit(Resource.Loading())
            Log.d("EducationRepo", "Getting education detail for slug: $slug")

            // Panggil endpoint detail yang benar
            val response = apiService.getEducationDetail(slug)

            if (response.isSuccessful) {
                val educationDetail = response.body()?.data
                if (educationDetail != null) {
                    emit(Resource.Success(educationDetail))
                } else {
                    Log.e("EducationRepo", "Education not found for slug: $slug")
                    emit(Resource.Error("Education not found"))
                }
            } else {
                Log.e("EducationRepo", "Detail API Error: ${response.code()} - ${response.message()}")
                emit(Resource.Error("Network error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Log.e("EducationRepo", "Detail Exception: ${e.message}", e)
            emit(Resource.Error(e.localizedMessage ?: "An unexpected error occurred"))
        }
    }
}