package com.tara.tara.data.repository

import com.tara.tara.data.model.PaginatedResponse
import com.tara.tara.data.model.Recipe
import com.tara.tara.data.model.RecipeCategory
import com.tara.tara.data.remote.api.RecipeApiService
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val apiService: RecipeApiService
) {

    fun searchRecipes(query: String, page: Int = 1, limit: Int = 20): Flow<Resource<List<Recipe>>> = flow {
        emit(Resource.Loading())
        try {
            val response = apiService.getRecipes(search = query, page = page, limit = limit)
            if (response.isSuccessful) {
                val recipes = response.body()?.data
                if (recipes != null) {
                    emit(Resource.Success(recipes))
                } else {
                    emit(Resource.Error("Resep tidak ditemukan"))
                }
            } else {
                emit(Resource.Error("Gagal memuat data: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan jaringan"))
        }
    }


    fun getCategoriesWithRecipes(): Flow<Resource<List<RecipeCategory>>> = flow {
        try {
            emit(Resource.Loading())
            val response = apiService.getCategoriesWithRecipes() // Panggil fungsi dari service

            if (response.isSuccessful) {
                val categoryList = response.body()?.data
                if (categoryList != null) {
                    emit(Resource.Success(categoryList))
                } else {
                    emit(Resource.Error("Data kategori resep tidak ditemukan"))
                }
            } else {
                emit(Resource.Error("Gagal memuat data: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan jaringan"))
        }
    }

    fun getRecipesByCategory(categorySlug: String, page: Int): Flow<Resource<PaginatedResponse<Recipe>>> = flow {
        emit(Resource.Loading())
        try {
            // Teruskan parameter 'page' ke panggilan ApiService
            val response = apiService.getRecipesByCategory(categorySlug = categorySlug, page = page)

            if (response.isSuccessful) {
                val paginatedResponse = response.body()
                if (paginatedResponse != null) {
                    // Kembalikan seluruh objek PaginatedResponse
                    emit(Resource.Success(paginatedResponse))
                } else {
                    emit(Resource.Error("Data resep tidak ditemukan"))
                }
            } else {
                emit(Resource.Error("Gagal memuat data resep: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan jaringan"))
        }
    }

    fun getRecipes(page: Int = 1, limit: Int = 20, categorySlug: String? = null): Flow<Resource<List<Recipe>>> = flow {
        try {
            emit(Resource.Loading())
            val response = apiService.getRecipes(page = page, limit = limit, categorySlug = categorySlug)
            if (response.isSuccessful) {
                val recipeList = response.body()?.data
                if (recipeList != null) {
                    emit(Resource.Success(recipeList))
                } else {
                    emit(Resource.Error("Data resep tidak ditemukan"))
                }
            } else {
                emit(Resource.Error("Gagal memuat data resep: ${response.message()}"))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan jaringan"))
        }
    }

    fun getRecipeDetail(slug: String): Flow<Resource<Recipe>> = flow {
        // 1. Mulai dengan emit Loading
        emit(Resource.Loading())

        // 2. Panggil API service
        val response = apiService.getRecipeDetail(slug)

        // 3. Proses respons jika berhasil
        if (response.isSuccessful) {
            // Ambil objek 'Recipe' dari dalam 'data'
            val recipeDetail = response.body()?.data

            if (recipeDetail != null) {
                emit(Resource.Success(recipeDetail))
            } else {
                emit(Resource.Error("Detail resep tidak ditemukan"))
            }
        } else {
            // Jika respons gagal (e.g., error 404, 500)
            emit(Resource.Error("Gagal memuat detail: ${response.message()}"))
        }
    }.catch { e ->
        // 4. Tangani SEMUA exception (koneksi, parsing, dll) di sini
        emit(Resource.Error(e.localizedMessage ?: "Terjadi kesalahan jaringan"))
    }
}