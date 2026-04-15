package com.tara.tara.data.remote.api

import com.tara.tara.data.model.ConsultationListResponse
import com.tara.tara.data.model.ConsultationRequest
import com.tara.tara.data.model.ConsultationResponse
import com.tara.tara.data.model.DeleteResponse
import com.tara.tara.data.model.MessageRequest
import com.tara.tara.data.model.MessageResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ConsultationApiService {
    @GET("consultations")
    suspend fun getConsultations(@Query("page") page: Int = 1): Response<ConsultationListResponse>

    @POST("consultations")
    suspend fun createConsultation(@Body request: ConsultationRequest): Response<ConsultationResponse>

    @GET("consultations/{id}")
    suspend fun getConsultationDetail(@Path("id") id: Int): Response<ConsultationResponse>

    @POST("consultations/{id}/reply")
    suspend fun replyToConsultation(
        @Path("id") id: Int,
        @Body request: MessageRequest
    ): Response<MessageResponse>

    @DELETE("consultations/{id}")
    suspend fun deleteConsultation(@Path("id") id: Int): Response<DeleteResponse>
}