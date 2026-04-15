package com.tara.tara.data.repository

import com.tara.tara.data.model.BalitaDetailResponse
import com.tara.tara.data.model.BalitaResponse
import com.tara.tara.data.remote.api.BalitaApiService
import com.tara.tara.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BalitaRepository @Inject constructor(
    private val apiService: BalitaApiService
) {

    fun getBalitas(page: Int = 1, search: String? = null): Flow<Resource<BalitaResponse>> = flow {
        try {
            emit(Resource.Loading())

            val response = apiService.getBalitas(page, search)

            if (response.isSuccessful) {
                response.body()?.let { balitaResponse ->
                    emit(Resource.Success(balitaResponse))
                } ?: emit(Resource.Error("Response body is null"))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: HttpException) {
            emit(Resource.Error("Network error: ${e.localizedMessage}"))
        } catch (e: IOException) {
            emit(Resource.Error("Network error: ${e.localizedMessage}"))
        } catch (e: Exception) {
            emit(Resource.Error("Unexpected error: ${e.localizedMessage}"))
        }
    }

    fun getBalitaDetail(id: Int): Flow<Resource<BalitaDetailResponse>> = flow {
        try {
            emit(Resource.Loading())

            val response = apiService.getBalitaDetail(id)

            if (response.isSuccessful) {
                response.body()?.let { balitaDetailResponse ->
                    emit(Resource.Success(balitaDetailResponse))
                } ?: emit(Resource.Error("Response body is null"))
            } else {
                emit(Resource.Error("Error: ${response.code()} ${response.message()}"))
            }
        } catch (e: HttpException) {
            emit(Resource.Error("Network error: ${e.localizedMessage}"))
        } catch (e: IOException) {
            emit(Resource.Error("Network error: ${e.localizedMessage}"))
        } catch (e: Exception) {
            emit(Resource.Error("Unexpected error: ${e.localizedMessage}"))
        }
    }
}