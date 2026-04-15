package com.tara.tara.data.remote.api

import com.tara.tara.data.model.BalitaDetailResponse
import com.tara.tara.data.model.BalitaResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BalitaApiService {

    @GET("balitas")
    suspend fun getBalitas(
        @Query("page") page: Int = 1,
        @Query("search") search: String? = null
    ): Response<BalitaResponse>

    @GET("balitas/{id}/measurements")
    suspend fun getBalitaDetail(
        @Path("id") id: Int
    ): Response<BalitaDetailResponse>
}